package com.skip.automation.api.models.response;

public record ShiftResponse(
        Long id,
        String zone,
        String startTime,
        String endTime,
        Integer capacity,
        Long bookedCount,
        Long availableSlots,
        String status,
        String createdAt
) {
}

