package com.nextstep.dao;

import com.nextstep.database.DatabaseConnection;
import com.nextstep.model.Event;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * EventDAO
 * 
 * Data Access Object (DAO) for managing placement events.
 * Provides CRUD operations for events created by placement officers.
 */
public class EventDAO {

    /**
     * Inserts a new event record into the database.
     * 
     * @param event Event entity to persist
     * @return Event the persisted event with database-assigned primary key
     * @throws SQLException on database error
     */
    public Event createEvent(Event event) throws SQLException {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        String sql = "INSERT INTO events (title, description, event_type, event_date, start_time, end_time, venue, organizer, max_attendees, current_attendees, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getDescription());
            stmt.setString(3, event.getEventType());
            stmt.setDate(4, java.sql.Date.valueOf(event.getEventDate()));
            stmt.setString(5, event.getStartTime());
            stmt.setString(6, event.getEndTime());
            stmt.setString(7, event.getVenue());
            stmt.setString(8, event.getOrganizer());
            stmt.setInt(9, event.getMaxAttendees());
            stmt.setInt(10, event.getCurrentAttendees());
            stmt.setString(11, event.getStatus());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating event failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    event.setId(generatedKeys.getInt(1));
                }
            }

            return event;
        }
    }

    /**
     * Finds an event by its primary key ID.
     * 
     * @param id event ID to look up
     * @return Event object if found, null otherwise
     * @throws SQLException on database error
     */
    public Event findById(int id) throws SQLException {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT id, title, description, event_type, event_date, start_time, end_time, venue, organizer, " +
                     "max_attendees, current_attendees, status, created_at, updated_at " +
                     "FROM events WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToEvent(rs);
                }
            }
        }
        return null;
    }

    /**
     * Retrieves all events ordered by event date descending.
     * 
     * @return List of all Event records
     * @throws SQLException on database error
     */
    public List<Event> findAllEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT id, title, description, event_type, event_date, start_time, end_time, venue, organizer, " +
                     "max_attendees, current_attendees, status, created_at, updated_at " +
                     "FROM events ORDER BY event_date DESC, start_time DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToEvent(rs));
            }
        }
        return list;
    }

    /**
     * Retrieves all upcoming events (event_date >= today) ordered by date ascending.
     * 
     * @return List of upcoming Event records
     * @throws SQLException on database error
     */
    public List<Event> findUpcomingEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT id, title, description, event_type, event_date, start_time, end_time, venue, organizer, " +
                     "max_attendees, current_attendees, status, created_at, updated_at " +
                     "FROM events WHERE event_date >= CURDATE() " +
                     "ORDER BY event_date ASC, start_time ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToEvent(rs));
            }
        }
        return list;
    }

    /**
     * Retrieves events by status.
     * 
     * @param status event status filter
     * @return List of events with matching status
     * @throws SQLException on database error
     */
    public List<Event> findByStatus(String status) throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT id, title, description, event_type, event_date, start_time, end_time, venue, organizer, " +
                     "max_attendees, current_attendees, status, created_at, updated_at " +
                     "FROM events WHERE status = ? ORDER BY event_date ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToEvent(rs));
                }
            }
        }
        return list;
    }

    /**
     * Updates an existing event.
     * 
     * @param event Event entity with updated values
     * @return boolean true if updated successfully
     * @throws SQLException on database error
     */
    public boolean updateEvent(Event event) throws SQLException {
        if (event == null || event.getId() <= 0) {
            return false;
        }

        String sql = "UPDATE events SET title = ?, description = ?, event_type = ?, event_date = ?, " +
                     "start_time = ?, end_time = ?, venue = ?, organizer = ?, max_attendees = ?, " +
                     "current_attendees = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getDescription());
            stmt.setString(3, event.getEventType());
            stmt.setDate(4, java.sql.Date.valueOf(event.getEventDate()));
            stmt.setString(5, event.getStartTime());
            stmt.setString(6, event.getEndTime());
            stmt.setString(7, event.getVenue());
            stmt.setString(8, event.getOrganizer());
            stmt.setInt(9, event.getMaxAttendees());
            stmt.setInt(10, event.getCurrentAttendees());
            stmt.setString(11, event.getStatus());
            stmt.setInt(12, event.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Updates the event status.
     * 
     * @param eventId event ID
     * @param status new status
     * @return boolean true if updated successfully
     * @throws SQLException on database error
     */
    public boolean updateEventStatus(int eventId, String status) throws SQLException {
        if (eventId <= 0 || status == null || status.trim().isEmpty()) {
            return false;
        }

        String sql = "UPDATE events SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, eventId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Increments the current attendees count for an event.
     * 
     * @param eventId event ID
     * @return boolean true if updated successfully
     * @throws SQLException on database error
     */
    public boolean incrementAttendees(int eventId) throws SQLException {
        String sql = "UPDATE events SET current_attendees = current_attendees + 1, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes an event by ID.
     * 
     * @param eventId event ID to delete
     * @return boolean true if deleted successfully
     * @throws SQLException on database error
     */
    public boolean deleteEvent(int eventId) throws SQLException {
        if (eventId <= 0) {
            return false;
        }

        String sql = "DELETE FROM events WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Counts the total number of events.
     * 
     * @return int total count of event records
     * @throws SQLException on database error
     */
    public int countEvents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM events";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * Counts upcoming events.
     * 
     * @return int count of upcoming events
     * @throws SQLException on database error
     */
    public int countUpcomingEvents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM events WHERE event_date >= CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * Helper method to map a ResultSet row to an Event model.
     */
    private Event mapRowToEvent(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        String eventType = rs.getString("event_type");
        LocalDate eventDate = rs.getDate("event_date") != null ? rs.getDate("event_date").toLocalDate() : null;
        String startTime = rs.getString("start_time");
        String endTime = rs.getString("end_time");
        String venue = rs.getString("venue");
        String organizer = rs.getString("organizer");
        int maxAttendees = rs.getInt("max_attendees");
        int currentAttendees = rs.getInt("current_attendees");
        String status = rs.getString("status");
        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = (createdTs != null) ? createdTs.toLocalDateTime() : null;
        Timestamp updatedTs = rs.getTimestamp("updated_at");
        LocalDateTime updatedAt = (updatedTs != null) ? updatedTs.toLocalDateTime() : null;

        return new Event(id, title, description, eventType, eventDate, startTime, endTime,
                        venue, organizer, maxAttendees, currentAttendees, status, createdAt, updatedAt);
    }
}