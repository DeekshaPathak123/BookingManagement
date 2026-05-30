package com.example.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateOfferingRequest {

    @NotNull(message = "Course Id is required")
    private Long courseId;

    @NotNull(message = "Teacher Id is required")
    private Long teacherId;

    @NotBlank(message = "Offering name is required")
    private String name;

    @NotBlank(message = "Timezone is required")
    private String timezone;

    public CreateOfferingRequest() {
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
}