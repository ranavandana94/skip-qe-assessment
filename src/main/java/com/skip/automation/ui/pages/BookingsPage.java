package com.skip.automation.ui.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BookingsPage extends BasePage {

    private final By bookingsTab = By.id("tab-bookings");
    private final By bookingsSection = By.id("bookings-section");

    public BookingsPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        waitForNotificationToDisappear();
        click(bookingsTab);
        waitForVisible(bookingsSection);
    }

    private String bookingRowSelector(long bookingId) {
        return "#bookings-table tbody tr[data-id='"
                + bookingId + "']";
    }

    private By bookingRow(long bookingId) {
        return By.cssSelector(bookingRowSelector(bookingId));
    }

    private By bookingStatus(long bookingId) {
        return By.cssSelector(
                bookingRowSelector(bookingId) + " .badge");
    }

    private By cancelButton(long bookingId) {
        return By.cssSelector(
                bookingRowSelector(bookingId)
                        + " button[data-action='cancel']");
    }

    public void waitForBooking(long bookingId) {
        waitForVisible(bookingRow(bookingId));
    }

    public String getBookingStatus(long bookingId) {
        return getText(bookingStatus(bookingId));
    }

    public String getCourierName(long bookingId) {
        return getText(By.cssSelector(
                bookingRowSelector(bookingId)
                        + " td:nth-child(2)"));
    }

    public String getShiftId(long bookingId) {
        return getText(By.cssSelector(
                bookingRowSelector(bookingId)
                        + " td:nth-child(3)"));
    }

    public String getZone(long bookingId) {
        return getText(By.cssSelector(
                bookingRowSelector(bookingId)
                        + " td:nth-child(4)"));
    }

    public boolean isCancelButtonEnabled(long bookingId) {
        return waitForVisible(cancelButton(bookingId))
                .isEnabled();
    }

    public void waitForBookingStatus(long bookingId,
                                     String expectedStatus) {

        wait.until(ExpectedConditions.textToBe(
                bookingStatus(bookingId), expectedStatus));
    }

    public void cancelBooking(long bookingId) {

        click(cancelButton(bookingId));

        Alert confirmationAlert = wait.until(
                ExpectedConditions.alertIsPresent());

        confirmationAlert.accept();
    }
}
