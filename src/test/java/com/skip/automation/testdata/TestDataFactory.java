package com.skip.automation.testdata;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skip.automation.api.models.request.CourierRequest;
import com.skip.automation.api.models.request.ShiftRequest;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public final class TestDataFactory {

    private static final ObjectMapper mapper = new ObjectMapper();

    private TestDataFactory() {
    }

    public static CourierRequest createCourier() {
        return createCourier(true);
    }

    public static CourierRequest createCourier(boolean active) {

        CourierRequest template = readJson(
                "courier.json", CourierRequest.class);

        String uniqueEmail = "automation."
                + UUID.randomUUID()
                + "@example.com";

        return new CourierRequest(
                template.name(),
                uniqueEmail,
                template.phone(),
                template.vehicleType(),
                active
        );
    }

    public static ShiftRequest createShift() {

        ShiftRequest template = readJson(
                "shift.json", ShiftRequest.class);

        return createShift(template.capacity());
    }

    public static ShiftRequest createShift(int capacity) {

        Instant startTime = Instant.now()
                .plus(1, ChronoUnit.DAYS)
                .truncatedTo(ChronoUnit.SECONDS);

        Instant endTime = startTime.plus(4, ChronoUnit.HOURS);

        return createShift(capacity, startTime, endTime);
    }

    public static ShiftRequest createShift(
            int capacity, Instant startTime, Instant endTime) {

        ShiftRequest template = readJson(
                "shift.json", ShiftRequest.class);

        return new ShiftRequest(
                template.zone(),
                startTime.toString(),
                endTime.toString(),
                capacity
        );
    }

    private static <T> T readJson(
            String fileName, Class<T> type) {

        String path = "testdata/" + fileName;

        try (InputStream input = TestDataFactory.class
                .getClassLoader()
                .getResourceAsStream(path)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Test data file not found: " + path);
            }

            return mapper.readValue(input, type);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to read test data: " + path, e);
        }
    }
}

