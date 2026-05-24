package com.satellite.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestConfig {

    private static final Properties DEFAULTS = new Properties();

    static {
        try (InputStream in = TestConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                DEFAULTS.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Cannot load config.properties: " + e.getMessage());
        }
    }

    private TestConfig() {
    }

    public static String serverBaseUrl() {
        return resolve("server.base.url");
    }

    public static String missionBaseUrl() {
        return resolve("mission.base.url");
    }

    public static String telemetryBaseUrl() {
        return resolve("telemetry.base.url");
    }

    private static String resolve(String key) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem.strip();
        }
        String envKey = key.toUpperCase().replace('.', '_');
        String fromEnv = System.getenv(envKey);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.strip();
        }
        return DEFAULTS.getProperty(key);
    }
}
