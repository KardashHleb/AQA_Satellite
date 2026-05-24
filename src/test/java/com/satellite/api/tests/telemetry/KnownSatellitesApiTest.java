package com.satellite.api.tests.telemetry;

import com.satellite.api.config.TestConfig;
import com.satellite.api.support.ApiPaths;
import com.satellite.api.support.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@Epic("Telemetry service")
@Feature("Registry")
class KnownSatellitesApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /api/telemetry/known-satellites")
    void getKnownSatellites() {
        given()
                .baseUri(TestConfig.telemetryBaseUrl())
                .when()
                .get(ApiPaths.KNOWN_SATELLITES)
                .then()
                .statusCode(200);
    }
}
