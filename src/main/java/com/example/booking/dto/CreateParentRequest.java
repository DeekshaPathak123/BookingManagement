package com.example.booking.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateParentRequest {

    @NotBlank(message = "Parent name is required")
    private String name;

    @NotBlank(message = "Timezone is required")
    private String timezone;

    public CreateParentRequest() {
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