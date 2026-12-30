package src.model;

import java.time.LocalDateTime;

/**
 * Represents a citizen suggestion for improving public parks or gardens.
 */
public class Suggestion {
    public enum Status { NEW, UNDER_REVIEW, IMPLEMENTED }

    private int id;
    private String citizenUsername;
    private String parkName;
    private String title;
    private String description;
    private LocalDateTime dateSubmitted;
    private Status status;

    public Suggestion(int id, String citizenUsername, String parkName, String title, String description) {
        this.id = id;
        this.citizenUsername = citizenUsername;
        this.parkName = parkName;
        this.title = title;
        this.description = description;
        this.dateSubmitted = LocalDateTime.now();
        this.status = Status.NEW;
    }

    public int getId() { return id; }
    public String getCitizenUsername() { return citizenUsername; }
    public String getParkName() { return parkName; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDateSubmitted() { return dateSubmitted; }
    public void setDateSubmitted(LocalDateTime dateSubmitted) { this.dateSubmitted = dateSubmitted; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
