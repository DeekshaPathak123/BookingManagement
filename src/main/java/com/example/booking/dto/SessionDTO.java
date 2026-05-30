package com.example.booking.dto;

import java.time.Instant;

public class SessionDTO {
    private Long id;
    private Long offeringId;
    private Instant startTime;
    private Instant endTime;
    private String startTimeInTimezone;
    private String endTimeInTimezone;

    public SessionDTO() {
    }

    public SessionDTO(Long id, Long offeringId, Instant startTime, Instant endTime) {
        this.id = id;
        this.offeringId = offeringId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOfferingId() {
        return offeringId;
    }

    public void setOfferingId(Long offeringId) {
        this.offeringId = offeringId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public String getStartTimeInTimezone() {
        return startTimeInTimezone;
    }

    public void setStartTimeInTimezone(String startTimeInTimezone) {
        this.startTimeInTimezone = startTimeInTimezone;
    }

    public String getEndTimeInTimezone() {
        return endTimeInTimezone;
    }

    public void setEndTimeInTimezone(String endTimeInTimezone) {
        this.endTimeInTimezone = endTimeInTimezone;
    }
}
