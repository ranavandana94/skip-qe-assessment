package com.skip.automation.api.models.response;

public record CourierResponse(
        Long id,
        String name,
        String email,
        String phone,
        String vehicleType,
        Boolean active,
        String createdAt
) {
}

