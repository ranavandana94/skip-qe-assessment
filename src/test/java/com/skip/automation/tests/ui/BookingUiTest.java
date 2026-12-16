package com.skip.automation.tests.ui;

import com.skip.automation.api.models.response.BookingResponse;
import com.skip.automation.api.models.response.CourierResponse;
import com.skip.automation.api.models.response.ShiftResponse;
import com.skip.automation.api.specifications.ResponseSpecFactory;
import com.skip.automation.base.BaseUiTest;
import com.skip.automation.ui.components.BookingModal;
import com.skip.automation.ui.components.NotificationComponent;
import com.skip.automation.ui.pages.BookingsPage;
import com.skip.automation.ui.pages.ShiftsPage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.*;

public class BookingUiTest extends BaseUiTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingUiTest.class);

    private Long createdShiftId;
    private Long createdCourierId;

    @Test(groups = {"ui", "smoke", "regression"},
            description = "Verify an active courier can book a shift through UI")
    public void shouldCreateBookingThroughUi() {

        // Arrange: Create independent test data through API
        CourierResponse courier = createCourier(true);
        createdCourierId = courier.id();

        ShiftResponse shift = createShift(2);
        createdShiftId = shift.id();

        ShiftsPage shiftsPage = new ShiftsPage(driver);
        BookingsPage bookingsPage = new BookingsPage(driver);

        NotificationComponent notification =
                new NotificationComponent(driver);

        // Navigate to shifts after test data creation
        shiftsPage.open();
        shiftsPage.waitForShift(shift.id());

        // Verify initial shift state
        assertEquals(
                shiftsPage.getShiftCapacity(shift.id()),
                "0 / 2",
                "Initial shift capacity mismatch");

        assertEquals(
                shiftsPage.getShiftStatus(shift.id()),
                "OPEN",
                "Shift should be open");

        assertTrue(
                shiftsPage.isBookButtonEnabled(shift.id()),
                "Book button should be enabled");

        // Act: Create booking through UI
        BookingModal bookingModal =
                shiftsPage.openBookingDialog(shift.id());

        assertTrue(
                bookingModal.getShiftSummary()
                        .startsWith("#" + shift.id() + " ·"),
                "Booking dialog should display the correct shift");

        bookingModal.selectCourier(courier.id());
        bookingModal.confirmBooking();

        // Verify success notification immediately
        assertEquals(
                notification.getSuccessMessage(),
                "Shift booked",
                "Booking success notification mismatch");

        // Verify updated shift capacity
        shiftsPage.waitForShiftCapacity(shift.id(), 1, 2);

        assertEquals(
                shiftsPage.getShiftCapacity(shift.id()),
                "1 / 2",
                "Shift capacity should reflect the new booking");

        assertEquals(
                shiftsPage.getShiftStatus(shift.id()),
                "OPEN",
                "Shift should remain open with available capacity");

        // Verify booking persistence through API
        List<BookingResponse> bookings =
                getTestBookings();

        assertEquals(bookings.size(), 1,
                "Exactly one booking should exist for the test courier");

        BookingResponse booking = bookings.get(0);

        assertNotNull(booking.id(),
                "Booking ID should not be null");

        assertEquals(booking.courierId(), courier.id(),
                "Persisted courier ID mismatch");

        assertEquals(booking.shiftId(), shift.id(),
                "Persisted shift ID mismatch");

        assertEquals(booking.status(), "CONFIRMED",
                "Persisted booking should be confirmed");

        // Verify booking details through UI
        bookingsPage.open();
        bookingsPage.waitForBooking(booking.id());

        assertEquals(
                bookingsPage.getBookingStatus(booking.id()),
                "CONFIRMED",
                "UI booking status mismatch");

        assertEquals(
                bookingsPage.getCourierName(booking.id()),
                courier.name(),
                "UI courier name mismatch");

        assertEquals(
                bookingsPage.getShiftId(booking.id()),
                "#" + shift.id(),
                "UI shift ID mismatch");

        assertEquals(
                bookingsPage.getZone(booking.id()),
                shift.zone(),
                "UI shift zone mismatch");

        assertTrue(
                bookingsPage.isCancelButtonEnabled(booking.id()),
                "Confirmed future booking should be cancellable");

        logger.info("UI booking successfully verified: {}",
                booking.id());
    }

    private List<BookingResponse> getTestBookings() {

        BookingResponse[] bookings = bookingClient
                .getBookingsByShift(createdShiftId)
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .extract()
                .as(BookingResponse[].class);

        return Arrays.stream(bookings)
                .filter(booking ->
                        createdCourierId.equals(booking.courierId()))
                .toList();
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupBooking() {

        if (createdShiftId == null || createdCourierId == null) {
            return;
        }

        try {
            for (BookingResponse booking : getTestBookings()) {

                if ("CONFIRMED".equals(booking.status())) {

                    logger.info("Cleaning up UI booking: {}",
                            booking.id());

                    bookingClient.cancelBooking(booking.id())
                            .then()
                            .spec(ResponseSpecFactory.getResponseSpec(200))
                            .body("status", equalTo("CANCELLED"));

                    logger.info("UI booking cleanup completed");
                }
            }
        } finally {
            createdShiftId = null;
            createdCourierId = null;
        }
    }
}
