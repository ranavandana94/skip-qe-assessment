
package com.skip.automation.ui.components;

import com.skip.automation.ui.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class BookingModal extends BasePage {

    private final By bookingDialog = By.id("book-dialog");
    private final By shiftSummary = By.id("book-shift-summary");
    private final By courierDropdown = By.id("book-courier");
    private final By confirmButton = By.id("book-confirm-btn");

    public BookingModal(WebDriver driver) {
        super(driver);
    }

    public void waitUntilOpen() {
        waitForVisible(bookingDialog);
    }

    public String getShiftSummary() {
        return getText(shiftSummary);
    }

    public void selectCourier(long courierId) {

        String value = String.valueOf(courierId);

        By courierOption = By.cssSelector(
                "#book-courier option[value='" + value + "']");

        wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        courierOption));

        Select courierSelect =
                new Select(waitForVisible(courierDropdown));

        courierSelect.selectByValue(value);
    }

    public void confirmBooking() {

        click(confirmButton);

        waitForInvisible(bookingDialog);
    }
}
