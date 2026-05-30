package com.example.booking.dto;

import jakarta.validation.constraints.NotNull;

public class CreateBookingRequest {

    @NotNull(message = "Parent Id is required")
    private Long parentId;

    @NotNull(message = "Offering Id is required")
    private Long offeringId;

    public CreateBookingRequest() {
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getOfferingId() {
        return offeringId;
    }

    public void setOfferingId(Long offeringId) {
        this.offeringId = offeringId;
    }
}