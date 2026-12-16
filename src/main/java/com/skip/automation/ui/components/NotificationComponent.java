package com.skip.automation.ui.components;

import com.skip.automation.ui.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class NotificationComponent extends BasePage {

    private final By successNotification =
            By.cssSelector(
                    "#notification.success:not(.hidden)");

    private final By errorNotification =
            By.cssSelector(
                    "#notification.error:not(.hidden)");

    public NotificationComponent(WebDriver driver) {
        super(driver);
    }

    public String getSuccessMessage() {
        return getText(successNotification);
    }

    public String getErrorMessage() {
        return getText(errorNotification);
    }

    public void waitForSuccessMessage(String expectedMessage) {

        wait.until(ExpectedConditions.textToBe(
                successNotification, expectedMessage));
    }
}
