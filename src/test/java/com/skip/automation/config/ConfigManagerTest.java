package com.skip.automation.config;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class ConfigManagerTest {

    @Test(groups = "framework")
    public void shouldLoadApplicationConfiguration() {

        assertFalse(ConfigManager.get("ui.base.url").isBlank(),
                "UI base URL should not be empty");

        assertFalse(ConfigManager.get("api.base.url").isBlank(),
                "API base URL should not be empty");

        assertTrue(ConfigManager.getInt("explicit.wait.seconds") > 0,
                "Explicit wait must be greater than zero");
    }

    @Test(groups = "framework")
    public void shouldSupportRuntimeOverrides() {

        String key = "ui.base.url";
        String originalValue = System.getProperty(key);

        try {
            System.setProperty(key, "http://localhost:9999");

            assertEquals(ConfigManager.get(key),
                    "http://localhost:9999",
                    "System property should override file configuration");

        } finally {
            if (originalValue == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, originalValue);
            }
        }
    }
}
