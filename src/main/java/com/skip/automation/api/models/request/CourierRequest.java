package com.skip.automation.api.models.request;

public record CourierRequest(
        String name,
        String email,
        String phone,
        String vehicleType,
        Boolean active
) {
}

