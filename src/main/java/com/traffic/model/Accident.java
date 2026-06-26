package com.traffic.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "accidents")
public class Accident {

    @Id
    private String id;

    private String location;
    private String description;
    private AccidentStatus status = AccidentStatus.REPORTED;
    private String reportedBy;              // username
    private LocalDateTime reportedAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Accident() {
    }

    public Accident(String location, String description, String reportedBy) {
        this.location = location;
        this.description = description;
        this.reportedBy = reportedBy;
        this.status = AccidentStatus.REPORTED;
        this.reportedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public AccidentStatus getStatus() {
        return status;
    }

    public void setStatus(AccidentStatus status) {
        this.status = status;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
