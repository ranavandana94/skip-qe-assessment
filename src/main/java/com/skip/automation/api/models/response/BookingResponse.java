package com.skip.automation.api.models.response;

public record BookingResponse(
        Long id,
        Long courierId,
        String courierName,
        Long shiftId,
        String zone,
        String shiftStart,
        String shiftEnd,
        String status,
        String createdAt,
        String cancelledAt
) {
}

