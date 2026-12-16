package com.skip.automation.driver;

import com.skip.automation.config.ConfigManager;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public final class DriverFactory {

    private static final Logger logger =
            LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver createDriver() {

        String browser = ConfigManager.get("browser");
        boolean headless = ConfigManager.getBoolean("headless");

        logger.info("Initializing browser: {}, headless: {}",
                browser, headless);

        if (!"chrome".equalsIgnoreCase(browser)) {
            throw new IllegalArgumentException(
                    "Unsupported browser: " + browser);
        }

        ChromeOptions options = new ChromeOptions();

        if (headless) {
            options.addArguments("--headless=new");
        }

        WebDriver driver = new ChromeDriver(options);

        try {
            driver.manage().window().setSize(new Dimension(
                    ConfigManager.getInt("browser.width"),
                    ConfigManager.getInt("browser.height")
            ));

            driver.manage().timeouts()
                    .implicitlyWait(Duration.ZERO);

            driver.manage().timeouts()
                    .pageLoadTimeout(Duration.ofSeconds(
                            ConfigManager.getInt(
                                    "page.load.timeout.seconds")));

            logger.info("Browser initialized successfully");

            return driver;

        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }
}
