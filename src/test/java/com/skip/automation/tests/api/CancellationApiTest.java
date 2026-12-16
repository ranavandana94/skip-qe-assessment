package com.skip.automation.tests.api;

import com.skip.automation.api.models.request.BookingRequest;
import com.skip.automation.api.models.response.BookingResponse;
import com.skip.automation.api.models.response.CourierResponse;
import com.skip.automation.api.models.response.ShiftResponse;
import com.skip.automation.api.specifications.ResponseSpecFactory;
import com.skip.automation.base.BaseApiTest;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.Instant;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

public class CancellationApiTest extends BaseApiTest {

    private static final long TIMESTAMP_TOLERANCE_NANOS = 1000L;

    @Test(groups = {"api", "smoke", "regression"},
            description = "Verify confirmed booking can be cancelled and shift capacity is restored")
    public void shouldCancelBookingSuccessfully() {

        // Create independent test data
        CourierResponse courier = createCourier(true);
        ShiftResponse shift = createShift(1);

        BookingResponse booking = bookingClient
                .createBooking(new BookingRequest(
                        courier.id(), shift.id()))
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(201))
                .body("id", notNullValue())
                .body("status", equalTo("CONFIRMED"))
                .extract()
                .as(BookingResponse.class);

        // Verify shift is full before cancellation
        ShiftResponse fullShift = shiftClient
                .getShift(shift.id())
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .extract()
                .as(ShiftResponse.class);

        assertEquals(fullShift.bookedCount(), Long.valueOf(1),
                "Shift should have one confirmed booking");

        assertEquals(fullShift.availableSlots(), Long.valueOf(0),
                "Shift should have no available slots");

        assertEquals(fullShift.status(), "FULL",
                "Shift should be full before cancellation");

        // Cancel booking and validate HTTP and JSON response
        BookingResponse cancelledBooking = bookingClient
                .cancelBooking(booking.id())
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .body("id", notNullValue())
                .body("courierId", notNullValue())
                .body("courierName", not(emptyOrNullString()))
                .body("shiftId", notNullValue())
                .body("zone", not(emptyOrNullString()))
                .body("shiftStart", notNullValue())
                .body("shiftEnd", notNullValue())
                .body("status", equalTo("CANCELLED"))
                .body("createdAt", notNullValue())
                .body("cancelledAt", notNullValue())
                .extract()
                .as(BookingResponse.class);

        // Assert: Validate cancelled booking details
        assertEquals(cancelledBooking.id(), booking.id(),
                "Booking ID should remain unchanged");

        assertEquals(cancelledBooking.courierId(), courier.id(),
                "Courier ID should remain unchanged");

        assertEquals(cancelledBooking.courierName(), courier.name(),
                "Courier name should remain unchanged");

        assertEquals(cancelledBooking.shiftId(), shift.id(),
                "Shift ID should remain unchanged");

        assertEquals(cancelledBooking.zone(), shift.zone(),
                "Shift zone should remain unchanged");

        assertEquals(Instant.parse(cancelledBooking.shiftStart()),
                Instant.parse(shift.startTime()),
                "Shift start time should remain unchanged");

        assertEquals(Instant.parse(cancelledBooking.shiftEnd()),
                Instant.parse(shift.endTime()),
                "Shift end time should remain unchanged");

        assertTimestampMatches(
                booking.createdAt(),
                cancelledBooking.createdAt());

        Instant createdAt =
                Instant.parse(cancelledBooking.createdAt());

        Instant cancelledAt =
                Instant.parse(cancelledBooking.cancelledAt());

        assertFalse(cancelledAt.isBefore(createdAt),
                "Cancellation cannot occur before booking creation");

        // Verify cancellation is persisted
        BookingResponse savedBooking = bookingClient
                .getBooking(booking.id())
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .extract()
                .as(BookingResponse.class);

        assertEquals(savedBooking.id(), booking.id(),
                "Persisted booking ID mismatch");

        assertEquals(savedBooking.courierId(), courier.id(),
                "Persisted courier ID mismatch");

        assertEquals(savedBooking.shiftId(), shift.id(),
                "Persisted shift ID mismatch");

        assertEquals(savedBooking.status(), "CANCELLED",
                "Cancellation should be persisted");

        assertNotNull(savedBooking.cancelledAt(),
                "Cancellation timestamp should be persisted");

        assertTimestampMatches(
                cancelledBooking.cancelledAt(),
                savedBooking.cancelledAt());

        // Verify shift capacity is restored
        ShiftResponse updatedShift = shiftClient
                .getShift(shift.id())
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .extract()
                .as(ShiftResponse.class);

        assertEquals(updatedShift.capacity(), shift.capacity(),
                "Total shift capacity should remain unchanged");

        assertEquals(updatedShift.bookedCount(), Long.valueOf(0),
                "Booked count should decrease to zero");

        assertEquals(updatedShift.availableSlots(), Long.valueOf(1),
                "Available slot should be restored");

        assertEquals(updatedShift.status(), "OPEN",
                "Shift should reopen after cancellation");
    }

    private void assertTimestampMatches(
            String expected, String actual) {

        long difference = Duration.between(
                Instant.parse(expected),
                Instant.parse(actual)
        ).abs().toNanos();

        assertTrue(difference <= TIMESTAMP_TOLERANCE_NANOS,
                "Timestamp difference exceeds tolerance: "
                        + difference + " ns");
    }
}

