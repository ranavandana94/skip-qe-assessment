package com.skip.automation.base;

import com.skip.automation.config.ConfigManager;
import com.skip.automation.driver.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;

public class BaseUiTest extends BaseApiTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BaseUiTest.class);

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {

        logger.info("Starting UI test setup");

        driver = DriverFactory.createDriver();

        String baseUrl = ConfigManager.get("ui.base.url");

        logger.info("Navigating to application: {}", baseUrl);

        driver.get(baseUrl);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {

        if (driver == null) {
            return;
        }

        try {

            if (result.getStatus() == ITestResult.FAILURE) {

                logger.error("UI test failed: {}", result.getName());

                captureFailureScreenshot(result.getName());
            }

        } finally {

            try {
                logger.info("Closing browser");
                driver.quit();

            } finally {
                driver = null;
            }
        }
    }

    private void captureFailureScreenshot(String testName) {

        try {

            byte[] screenshot = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);

            Allure.addAttachment(
                    "Failure screenshot - " + testName,
                    "image/png",
                    new ByteArrayInputStream(screenshot),
                    ".png"
            );

            logger.info("Failure screenshot attached to Allure");

        } catch (RuntimeException e) {

            logger.warn(
                    "Unable to capture failure screenshot", e);
        }
    }
}
