
package com.skip.automation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import com.skip.automation.ui.components.BookingModal;

public class ShiftsPage extends BasePage {

    private final By shiftsTab = By.id("tab-shifts");
    private final By shiftsSection = By.id("shifts-section");

    public ShiftsPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        waitForNotificationToDisappear();
        click(shiftsTab);
        waitForVisible(shiftsSection);
    }

    private String shiftRowSelector(long shiftId) {
        return "#shifts-table tbody tr[data-id='" + shiftId + "']";
    }

    private By shiftRow(long shiftId) {
        return By.cssSelector(shiftRowSelector(shiftId));
    }

    private By bookButton(long shiftId) {
        return By.cssSelector(
                shiftRowSelector(shiftId)
                        + " button[data-action='book']");
    }

    private By shiftStatus(long shiftId) {
        return By.cssSelector(
                shiftRowSelector(shiftId) + " .badge");
    }

    private By shiftCapacity(long shiftId) {
        return By.cssSelector(
                shiftRowSelector(shiftId) + " td:nth-child(5)");
    }

    public void waitForShift(long shiftId) {
        waitForVisible(shiftRow(shiftId));
    }

    public String getShiftStatus(long shiftId) {
        return getText(shiftStatus(shiftId));
    }

    public String getShiftCapacity(long shiftId) {
        return getText(shiftCapacity(shiftId));
    }

    public void waitForShiftStatus(long shiftId,
                                   String expectedStatus) {

        wait.until(ExpectedConditions.textToBe(
                shiftStatus(shiftId), expectedStatus));
    }

    public void waitForShiftCapacity(long shiftId,
                                     int booked,
                                     int capacity) {

        String expectedCapacity = booked + " / " + capacity;

        wait.until(ExpectedConditions.textToBe(
                shiftCapacity(shiftId), expectedCapacity));
    }

    public boolean isBookButtonEnabled(long shiftId) {
        return waitForVisible(bookButton(shiftId)).isEnabled();
    }

    public BookingModal openBookingDialog(long shiftId) {

        click(bookButton(shiftId));

        BookingModal bookingModal = new BookingModal(driver);
        bookingModal.waitUntilOpen();

        return bookingModal;
    }
}
