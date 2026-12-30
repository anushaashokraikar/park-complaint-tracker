package src.model;

import java.time.LocalDateTime;

/**
 * Represents a park or garden maintenance complaint with date & validation tracking.
 */
public class Complaint {
    public enum Status { PENDING, ASSIGNED, IN_PROGRESS, RESOLVED, REJECTED }
    public enum ValidationStatus { PENDING_REVIEW, VALIDATED, INVALID }

    public static final String[] CATEGORIES = {
        "Garbage Accumulation",
        "Damaged Park Benches",
        "Broken Streetlights",
        "Damaged Playground Equipment",
        "Water Leakage",
        "Unclean Garden Areas",
        "Damaged Walking Pathways",
        "Safety / Emergency Hazard",
        "Other"
    };

    private int id;
    private String citizenUsername;
    private String parkName;
    private String location;
    private String category;
    private String description;
    private String imagePath;
    private Status status;
    private ValidationStatus validationStatus;
    private String assignedStaff;
    private String staffRemarks;
    private String feedback;
    private int rating;
    private LocalDateTime dateReported;
    private LocalDateTime lastUpdated;
    private boolean emergency;

    public Complaint(int id, String citizenUsername, String parkName, String location,
                     String category, String description, String imagePath, boolean emergency) {
        this.id = id;
        this.citizenUsername = citizenUsername;
        this.parkName = parkName;
        this.location = location;
        this.category = (category == null || category.isBlank()) ? "Other" : category;
        this.description = description;
        this.imagePath = imagePath == null ? "" : imagePath;
        this.status = Status.PENDING;
        this.validationStatus = ValidationStatus.PENDING_REVIEW;
        this.assignedStaff = "";
        this.staffRemarks = "";
        this.feedback = "";
        this.rating = 0;
        this.dateReported = LocalDateTime.now();
        this.lastUpdated = this.dateReported;
        this.emergency = emergency;
    }

    public int getId() { return id; }
    public String getCitizenUsername() { return citizenUsername; }
    public String getParkName() { return parkName; }
    public String getLocation() { return location; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath == null ? "" : imagePath; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) {
        this.status = status;
        this.lastUpdated = LocalDateTime.now();
    }

    public ValidationStatus getValidationStatus() { return validationStatus; }
    public void setValidationStatus(ValidationStatus validationStatus) {
        this.validationStatus = validationStatus;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getAssignedStaff() { return assignedStaff; }
    public void setAssignedStaff(String assignedStaff) {
        this.assignedStaff = assignedStaff == null ? "" : assignedStaff;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getStaffRemarks() { return staffRemarks; }
    public void setStaffRemarks(String staffRemarks) {
        this.staffRemarks = staffRemarks == null ? "" : staffRemarks;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback == null ? "" : feedback; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public LocalDateTime getDateReported() { return dateReported; }
    public void setDateReported(LocalDateTime dateReported) { this.dateReported = dateReported; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public boolean isEmergency() { return emergency; }
    public void setEmergency(boolean emergency) { this.emergency = emergency; }
}
