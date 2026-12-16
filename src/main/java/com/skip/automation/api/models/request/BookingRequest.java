package com.skip.automation.api.models.request;

public record BookingRequest(
        Long courierId,
        Long shiftId
) {
}

