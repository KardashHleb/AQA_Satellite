package com.satellite.api.tests.server;

import com.satellite.api.config.TestConfig;
import com.satellite.api.support.ApiPaths;
import com.satellite.api.support.BaseApiTest;
import com.satellite.api.support.JsonBodies;
import com.satellite.api.support.SatelliteIds;
import com.satellite.api.support.TestData;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.equalTo;

@Epic("Server")
@Feature("CRUD energy systems")
class EnergySystemCrudApiTest extends BaseApiTest {

    private final String baseUrl = TestConfig.serverBaseUrl();

    @Test
    @DisplayName("GET /api/crud/energy-systems/{id}")
    void getEnergySystem() {
        String constellation = TestData.uniqueName("Energy");
        try {
            SatelliteIds ids = createTempSatellite(constellation);

            given()
                    .baseUri(baseUrl)
                    .pathParam("id", ids.energyId())
                    .when()
                    .get(ApiPaths.CRUD_ENERGY_BY_ID)
                    .then()
                    .statusCode(200)
                    .body("id", equalTo((int) ids.energyId()));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("PATCH /api/crud/energy-systems/{id}")
    void patchEnergySystem() {
        String constellation = TestData.uniqueName("Energy");
        try {
            SatelliteIds ids = createTempSatellite(constellation);

            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .pathParam("id", ids.energyId())
                    .body(JsonBodies.updateBattery(0.75))
                    .when()
                    .patch(ApiPaths.CRUD_ENERGY_BY_ID)
                    .then()
                    .statusCode(200)
                    .body("batteryLevel", equalTo(0.75f));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("PATCH /api/crud/energy-systems/{id} - 400 for a battery level above 1.0")
    void patchEnergySystemWithInvalidBatteryReturns400() {
        String constellation = TestData.uniqueName("Energy");
        try {
            SatelliteIds ids = createTempSatellite(constellation);

            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .pathParam("id", ids.energyId())
                    .body(JsonBodies.updateBattery(1.5))
                    .when()
                    .patch(ApiPaths.CRUD_ENERGY_BY_ID)
                    .then()
                    .statusCode(400);
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    private SatelliteIds createTempSatellite(String constellation) {
        TestData.createConstellation(baseUrl, constellation);
        return TestData.createImagingSatellite(baseUrl, constellation, TestData.uniqueName("Sat"));
    }
}
