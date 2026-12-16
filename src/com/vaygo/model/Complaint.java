package com.vaygo.model;

import java.sql.Timestamp;

/**
 * Complaint model for safety incidents and student dispute moderation.
 */
public class Complaint {
    private int complaintId;
    private int filedBy;
    private int accusedUserId;
    private Integer rideId;
    private String subject;
    private String description;
    private String status; // "OPEN", "IN_INVESTIGATION", "RESOLVED", "DISMISSED"
    private String adminNotes;
    private Timestamp createdAt;

    // Display fields
    private String filerName;
    private String accusedName;

    public Complaint() {
        this.status = "OPEN";
    }

    public Complaint(int complaintId, int filedBy, int accusedUserId, Integer rideId,
                     String subject, String description, String status, String adminNotes) {
        this.complaintId = complaintId;
        this.filedBy = filedBy;
        this.accusedUserId = accusedUserId;
        this.rideId = rideId;
        this.subject = subject;
        this.description = description;
        this.status = status;
        this.adminNotes = adminNotes;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public int getFiledBy() {
        return filedBy;
    }

    public void setFiledBy(int filedBy) {
        this.filedBy = filedBy;
    }

    public int getAccusedUserId() {
        return accusedUserId;
    }

    public void setAccusedUserId(int accusedUserId) {
        this.accusedUserId = accusedUserId;
    }

    public Integer getRideId() {
        return rideId;
    }

    public void setRideId(Integer rideId) {
        this.rideId = rideId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getFilerName() {
        return filerName;
    }

    public void setFilerName(String filerName) {
        this.filerName = filerName;
    }

    public String getAccusedName() {
        return accusedName;
    }

    public void setAccusedName(String accusedName) {
        this.accusedName = accusedName;
    }
}
