package com.skip.automation.tests.ui;

import com.skip.automation.api.models.request.BookingRequest;
import com.skip.automation.api.models.response.BookingResponse;
import com.skip.automation.api.models.response.CourierResponse;
import com.skip.automation.api.models.response.ShiftResponse;
import com.skip.automation.api.specifications.ResponseSpecFactory;
import com.skip.automation.base.BaseUiTest;
import com.skip.automation.ui.components.NotificationComponent;
import com.skip.automation.ui.pages.BookingsPage;
import com.skip.automation.ui.pages.ShiftsPage;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.time.Instant;

import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.*;

public class CancellationUiTest extends BaseUiTest {

    private static final Logger logger =
            LoggerFactory.getLogger(CancellationUiTest.class);

    private Long createdBookingId;

    @Test(groups = {"ui", "smoke", "regression"},
            description = "Verify booking cancellation through UI restores shift capacity")
    public void shouldCancelBookingThroughUi() {

        // Arrange: Create independent test data
        CourierResponse courier = createCourier(true);
        ShiftResponse shift = createShift(1);

        BookingRequest request =
                new BookingRequest(courier.id(), shift.id());

        Response response = bookingClient.createBooking(request);

        if (response.statusCode() == 201) {
            createdBookingId = response.jsonPath().getLong("id");
        }

        BookingResponse booking = response
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(201))
                .body("status", equalTo("CONFIRMED"))
                .extract()
                .as(BookingResponse.class);

        ShiftsPage shiftsPage = new ShiftsPage(driver);
        BookingsPage bookingsPage = new BookingsPage(driver);

        NotificationComponent notification =
                new NotificationComponent(driver);

        // Verify initial shift state through UI
        shiftsPage.open();
        shiftsPage.waitForShift(shift.id());

        assertEquals(
                shiftsPage.getShiftCapacity(shift.id()),
                "1 / 1",
                "Shift should be fully booked");

        assertEquals(
                shiftsPage.getShiftStatus(shift.id()),
                "FULL",
                "Shift status should be FULL");

        assertFalse(
                shiftsPage.isBookButtonEnabled(shift.id()),
                "Book button should be disabled for a full shift");

        // Verify initial booking state
        bookingsPage.open();
        bookingsPage.waitForBooking(booking.id());

        assertEquals(
                bookingsPage.getBookingStatus(booking.id()),
                "CONFIRMED",
                "Booking should initially be confirmed");

        assertTrue(
                bookingsPage.isCancelButtonEnabled(booking.id()),
                "Cancel button should be enabled");

        // Act: Cancel booking through UI
        bookingsPage.cancelBooking(booking.id());

        // Verify success notification immediately
        assertEquals(
                notification.getSuccessMessage(),
                "Booking cancelled",
                "Cancellation notification mismatch");

        // Verify updated booking state
        bookingsPage.waitForBookingStatus(
                booking.id(), "CANCELLED");

        assertEquals(
                bookingsPage.getBookingStatus(booking.id()),
                "CANCELLED",
                "Booking status should be CANCELLED");

        assertFalse(
                bookingsPage.isCancelButtonEnabled(booking.id()),
                "Cancel button should be disabled after cancellation");

        // Verify restored shift availability
        shiftsPage.open();
        shiftsPage.waitForShiftCapacity(shift.id(), 0, 1);
        shiftsPage.waitForShiftStatus(shift.id(), "OPEN");

        assertEquals(
                shiftsPage.getShiftCapacity(shift.id()),
                "0 / 1",
                "Shift capacity should be restored");

        assertEquals(
                shiftsPage.getShiftStatus(shift.id()),
                "OPEN",
                "Shift should be available again");

        assertTrue(
                shiftsPage.isBookButtonEnabled(shift.id()),
                "Book button should be enabled after cancellation");

        // Verify booking persistence through API
        BookingResponse cancelledBooking = bookingClient
                .getBooking(booking.id())
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .extract()
                .as(BookingResponse.class);

        assertEquals(cancelledBooking.id(), booking.id(),
                "Booking ID should remain unchanged");

        assertEquals(cancelledBooking.courierId(), courier.id(),
                "Courier ID should remain unchanged");

        assertEquals(cancelledBooking.shiftId(), shift.id(),
                "Shift ID should remain unchanged");

        assertEquals(cancelledBooking.status(), "CANCELLED",
                "Persisted booking status mismatch");

        assertNotNull(cancelledBooking.cancelledAt(),
                "Cancellation timestamp should be populated");

        assertFalse(
                Instant.parse(cancelledBooking.cancelledAt())
                        .isBefore(Instant.parse(cancelledBooking.createdAt())),
                "Cancellation timestamp cannot precede creation");

        // Verify shift persistence through API
        ShiftResponse updatedShift = shiftClient
                .getShift(shift.id())
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .extract()
                .as(ShiftResponse.class);

        assertEquals(updatedShift.capacity(), shift.capacity(),
                "Total capacity should remain unchanged");

        assertEquals(updatedShift.bookedCount(), Long.valueOf(0),
                "Booked count should be zero");

        assertEquals(updatedShift.availableSlots(), Long.valueOf(1),
                "Available slot should be restored");

        assertEquals(updatedShift.status(), "OPEN",
                "Persisted shift status should be OPEN");

        logger.info(
                "UI cancellation successfully verified: {}",
                booking.id());
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupBooking() {

        if (createdBookingId == null) {
            return;
        }

        try {
            BookingResponse booking = bookingClient
                    .getBooking(createdBookingId)
                    .then()
                    .spec(ResponseSpecFactory.getResponseSpec(200))
                    .extract()
                    .as(BookingResponse.class);

            if ("CONFIRMED".equals(booking.status())) {

                logger.info("Cleaning up confirmed booking: {}",
                        createdBookingId);

                bookingClient.cancelBooking(createdBookingId)
                        .then()
                        .spec(ResponseSpecFactory.getResponseSpec(200))
                        .body("status", equalTo("CANCELLED"));

            } else {
                logger.info(
                        "No cancellation cleanup required for booking: {}",
                        createdBookingId);
            }

        } finally {
            createdBookingId = null;
        }
    }
}
