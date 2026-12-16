package com.skip.automation.ui.pages;

import com.skip.automation.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    private final By notification =
            By.id("notification");

    protected BasePage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                        ConfigManager.getInt("explicit.wait.seconds"))
        );
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(
                        ExpectedConditions.elementToBeClickable(locator))
                .click();
    }

    protected void type(By locator, String value) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(value);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    protected void waitForInvisible(By locator) {
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void waitForNotificationToDisappear() {
        waitForInvisible(notification);
    }
}
