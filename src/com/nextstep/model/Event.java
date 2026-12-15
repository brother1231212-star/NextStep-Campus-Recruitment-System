package com.nextstep.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Event
 * 
 * Domain model representing a placement-related event.
 * Placement Officers can create and manage events.
 * Students can view upcoming placement activities.
 */
public class Event {

    private int id;
    private String title;
    private String description;
    private String eventType; // e.g., "WORKSHOP", "SEMINAR", "JOB_FAIR", "INTERVIEW", "TRAINING"
    private LocalDate eventDate;
    private String startTime;
    private String endTime;
    private String venue;
    private String organizer;
    private int maxAttendees;
    private int currentAttendees;
    private String status; // "UPCOMING", "ONGOING", "COMPLETED", "CANCELLED"
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Default constructor.
     */
    public Event() {
        this.status = "UPCOMING";
        this.currentAttendees = 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Constructor for creating a new event prior to database insertion.
     */
    public Event(String title, String description, String eventType, LocalDate eventDate,
                 String startTime, String endTime, String venue, String organizer, int maxAttendees) {
        this();
        this.title = title;
        this.description = description;
        this.eventType = eventType;
        this.eventDate = eventDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.venue = venue;
        this.organizer = organizer;
        this.maxAttendees = maxAttendees;
    }

    /**
     * Full constructor for retrieving events from the database.
     */
    public Event(int id, String title, String description, String eventType, LocalDate eventDate,
                 String startTime, String endTime, String venue, String organizer,
                 int maxAttendees, int currentAttendees, String status,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.eventType = eventType;
        this.eventDate = eventDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.venue = venue;
        this.organizer = organizer;
        this.maxAttendees = maxAttendees;
        this.currentAttendees = currentAttendees;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getOrganizer() {
        return organizer;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public int getMaxAttendees() {
        return maxAttendees;
    }

    public void setMaxAttendees(int maxAttendees) {
        this.maxAttendees = maxAttendees;
    }

    public int getCurrentAttendees() {
        return currentAttendees;
    }

    public void setCurrentAttendees(int currentAttendees) {
        this.currentAttendees = currentAttendees;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Checks if the event is upcoming (date is in the future).
     */
    public boolean isUpcoming() {
        return eventDate != null && eventDate.isAfter(LocalDate.now().minusDays(1));
    }

    /**
     * Checks if the event has available spots.
     */
    public boolean hasAvailableSpots() {
        return maxAttendees <= 0 || currentAttendees < maxAttendees;
    }

    /**
     * Gets the attendance percentage.
     */
    public double getAttendancePercentage() {
        if (maxAttendees <= 0) return 0.0;
        return ((double) currentAttendees / maxAttendees) * 100.0;
    }

    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", eventType='" + eventType + '\'' +
                ", eventDate=" + eventDate +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                ", venue='" + venue + '\'' +
                ", organizer='" + organizer + '\'' +
                ", maxAttendees=" + maxAttendees +
                ", currentAttendees=" + currentAttendees +
                ", status='" + status + '\'' +
                '}';
    }
}