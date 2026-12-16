package com.skip.automation.tests.api;

import com.skip.automation.api.models.request.BookingRequest;
import com.skip.automation.api.models.response.BookingResponse;
import com.skip.automation.api.models.response.CourierResponse;
import com.skip.automation.api.models.response.ShiftResponse;
import com.skip.automation.api.specifications.ResponseSpecFactory;
import com.skip.automation.base.BaseApiTest;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.Instant;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

public class BookingApiTest extends BaseApiTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingApiTest.class);

    private static final long TIMESTAMP_TOLERANCE_NANOS = 1000L;

    private Long createdBookingId;

    @Test(groups = {"api", "smoke", "regression"},
            description = "Verify an active courier can book an available shift")
    public void shouldCreateBookingSuccessfully() {

        // Arrange: Create independent test data
        CourierResponse courier = createCourier(true);
        ShiftResponse shift = createShift(2);

        // Verify preconditions
        assertEquals(courier.active(), Boolean.TRUE,
                "Courier must be active");

        assertEquals(shift.bookedCount(), Long.valueOf(0),
                "New shift should have no bookings");

        assertEquals(shift.availableSlots(), Long.valueOf(2),
                "New shift should have two available slots");

        assertEquals(shift.status(), "OPEN",
                "Shift must be open for booking");

        BookingRequest request =
                new BookingRequest(courier.id(), shift.id());

        // Create booking
        Response response = bookingClient.createBooking(request);

        // Capture booking ID before assertions for cleanup
        if (response.statusCode() == 201) {
            createdBookingId = response.jsonPath().getLong("id");
        }

        // Validate HTTP status, response time and JSON structure
        BookingResponse booking = response
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(201))
                .body("$", hasKey("cancelledAt"))
                .body("id", notNullValue())
                .body("courierId", notNullValue())
                .body("courierName", not(emptyOrNullString()))
                .body("shiftId", notNullValue())
                .body("zone", not(emptyOrNullString()))
                .body("shiftStart", notNullValue())
                .body("shiftEnd", notNullValue())
                .body("status", equalTo("CONFIRMED"))
                .body("createdAt", notNullValue())
                .body("cancelledAt", nullValue())
                .extract()
                .as(BookingResponse.class);

        // Assert: Validate booking business data
        assertTrue(booking.id() > 0,
                "Booking ID should be positive");

        assertEquals(booking.courierId(), courier.id(),
                "Courier ID mismatch");

        assertEquals(booking.courierName(), courier.name(),
                "Courier name mismatch");

        assertEquals(booking.shiftId(), shift.id(),
                "Shift ID mismatch");

        assertEquals(booking.zone(), shift.zone(),
                "Shift zone mismatch");

        assertEquals(Instant.parse(booking.shiftStart()),
                Instant.parse(shift.startTime()),
                "Shift start time mismatch");

        assertEquals(Instant.parse(booking.shiftEnd()),
                Instant.parse(shift.endTime()),
                "Shift end time mismatch");

        // Verify booking is persisted
        BookingResponse savedBooking = bookingClient
                .getBooking(booking.id())
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .extract()
                .as(BookingResponse.class);

        assertEquals(savedBooking.id(), booking.id(),
                "Persisted booking ID mismatch");

        assertEquals(savedBooking.courierId(), booking.courierId(),
                "Persisted courier ID mismatch");

        assertEquals(savedBooking.courierName(), booking.courierName(),
                "Persisted courier name mismatch");

        assertEquals(savedBooking.shiftId(), booking.shiftId(),
                "Persisted shift ID mismatch");

        assertEquals(savedBooking.zone(), booking.zone(),
                "Persisted zone mismatch");

        assertEquals(savedBooking.status(), booking.status(),
                "Persisted booking status mismatch");

        assertEquals(Instant.parse(savedBooking.shiftStart()),
                Instant.parse(booking.shiftStart()),
                "Persisted shift start mismatch");

        assertEquals(Instant.parse(savedBooking.shiftEnd()),
                Instant.parse(booking.shiftEnd()),
                "Persisted shift end mismatch");

        assertNull(savedBooking.cancelledAt(),
                "Confirmed booking should not be cancelled");

        // Account for observed timestamp precision differences
        assertNotNull(savedBooking.createdAt(),
                "Persisted creation timestamp should not be null");

        long timestampDifference = Duration.between(
                Instant.parse(booking.createdAt()),
                Instant.parse(savedBooking.createdAt())
        ).abs().toNanos();

        assertTrue(timestampDifference <= TIMESTAMP_TOLERANCE_NANOS,
                "Created timestamp precision difference exceeds tolerance: "
                        + timestampDifference + " ns");

        // Verify shift capacity after booking
        ShiftResponse updatedShift = shiftClient
                .getShift(shift.id())
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .extract()
                .as(ShiftResponse.class);

        assertEquals(updatedShift.capacity(), shift.capacity(),
                "Total shift capacity should remain unchanged");

        assertEquals(updatedShift.bookedCount(), Long.valueOf(1),
                "Booked count should increase to 1");

        assertEquals(updatedShift.availableSlots(), Long.valueOf(1),
                "Available slots should decrease to 1");

        assertEquals(updatedShift.status(), "OPEN",
                "Shift should remain open when slots are available");
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupBooking() {

        if (createdBookingId == null) {
            return;
        }

        try {
            logger.info("Cleaning up booking: {}", createdBookingId);

            bookingClient.cancelBooking(createdBookingId)
                    .then()
                    .spec(ResponseSpecFactory.getResponseSpec(200))
                    .body("status", equalTo("CANCELLED"));

            logger.info("Booking cleanup completed successfully");

        } finally {
            createdBookingId = null;
        }
    }
}
