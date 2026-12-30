package src.model;

import java.time.LocalDateTime;

/**
 * Represents a lost or found item reported in a public park.
 */
public class LostFoundItem {
    public enum Type { LOST, FOUND }
    public enum Status { OPEN, CLAIMED, CLOSED }

    private int id;
    private String reportedBy;
    private Type type;
    private String itemName;
    private String parkName;
    private String location;
    private String description;
    private String contactInfo;
    private LocalDateTime dateReported;
    private Status status;
    private String claimedBy;

    public LostFoundItem(int id, String reportedBy, Type type, String itemName, String parkName,
                         String location, String description, String contactInfo) {
        this.id = id;
        this.reportedBy = reportedBy;
        this.type = type;
        this.itemName = itemName;
        this.parkName = parkName;
        this.location = location;
        this.description = description;
        this.contactInfo = contactInfo == null ? "" : contactInfo;
        this.dateReported = LocalDateTime.now();
        this.status = Status.OPEN;
        this.claimedBy = "";
    }

    public int getId() { return id; }
    public String getReportedBy() { return reportedBy; }
    public Type getType() { return type; }
    public String getItemName() { return itemName; }
    public String getParkName() { return parkName; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getContactInfo() { return contactInfo; }
    public LocalDateTime getDateReported() { return dateReported; }
    public void setDateReported(LocalDateTime dateReported) { this.dateReported = dateReported; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getClaimedBy() { return claimedBy; }
    public void setClaimedBy(String claimedBy) { this.claimedBy = claimedBy == null ? "" : claimedBy; }
}
