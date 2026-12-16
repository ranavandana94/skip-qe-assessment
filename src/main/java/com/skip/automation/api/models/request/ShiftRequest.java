package com.skip.automation.api.models.request;

public record ShiftRequest(
        String zone,
        String startTime,
        String endTime,
        Integer capacity
) {
}

