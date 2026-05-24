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
        TempSatellite temp = createTempSatellite();
        try {
            given()
                    .baseUri(baseUrl)
                    .pathParam("id", temp.ids().energyId())
                    .when()
                    .get(ApiPaths.CRUD_ENERGY_BY_ID)
                    .then()
                    .statusCode(200)
                    .body("id", equalTo((int) temp.ids().energyId()));
        } finally {
            TestData.deleteConstellation(baseUrl, temp.constellationName());
        }
    }

    @Test
    @DisplayName("PATCH /api/crud/energy-systems/{id}")
    void patchEnergySystem() {
        TempSatellite temp = createTempSatellite();
        try {
            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .pathParam("id", temp.ids().energyId())
                    .body(JsonBodies.updateBattery(0.75))
                    .when()
                    .patch(ApiPaths.CRUD_ENERGY_BY_ID)
                    .then()
                    .statusCode(200)
                    .body("batteryLevel", equalTo(0.75f));
        } finally {
            TestData.deleteConstellation(baseUrl, temp.constellationName());
        }
    }

    private TempSatellite createTempSatellite() {
        String constellation = TestData.uniqueName("Energy");
        TestData.createConstellation(baseUrl, constellation);
        SatelliteIds ids = TestData.createImagingSatellite(baseUrl, constellation, TestData.uniqueName("Sat"));
        return new TempSatellite(constellation, ids);
    }

    private record TempSatellite(String constellationName, SatelliteIds ids) {
    }
}
