package com.satellite.api.tests.telemetry;

import com.satellite.api.config.TestConfig;
import com.satellite.api.support.ApiPaths;
import com.satellite.api.support.BaseApiTest;
import com.satellite.api.support.TestData;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.hasItem;

@Epic("Telemetry service")
@Feature("Registry")
class KnownSatellitesApiTest extends BaseApiTest {

    // The server publishes satellite events through an outbox (polled every 5 s by default) and Kafka,
    // so the telemetry registry is updated asynchronously.
    private static final Duration REGISTRY_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration POLL_INTERVAL = Duration.ofSeconds(2);

    private final String serverUrl = TestConfig.serverBaseUrl();
    private final String telemetryUrl = TestConfig.telemetryBaseUrl();

    @Test
    @DisplayName("GET /api/telemetry/known-satellites")
    void getKnownSatellites() {
        String constellation = TestData.uniqueName("Telemetry");
        String satellite = TestData.uniqueName("Sat");

        try {
            TestData.createConstellation(serverUrl, constellation);
            TestData.createImagingSatellite(serverUrl, constellation, satellite);

            await()
                    .atMost(REGISTRY_TIMEOUT)
                    .pollInterval(POLL_INTERVAL)
                    .untilAsserted(() -> given()
                            .baseUri(telemetryUrl)
                            .when()
                            .get(ApiPaths.KNOWN_SATELLITES)
                            .then()
                            .statusCode(200)
                            .body("$", hasEntry(equalTo(constellation), hasItem(satellite))));
        } finally {
            TestData.deleteConstellationQuietly(serverUrl, constellation);
        }
    }
}
