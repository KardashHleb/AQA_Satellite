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
@Feature("CRUD satellite states")
class SatelliteStateCrudApiTest extends BaseApiTest {

    private final String baseUrl = TestConfig.serverBaseUrl();

    @Test
    @DisplayName("GET /api/crud/satellite-states/{id}")
    void getSatelliteState() {
        String constellation = TestData.uniqueName("State");
        try {
            SatelliteIds ids = createTempSatellite(constellation);

            given()
                    .baseUri(baseUrl)
                    .pathParam("id", ids.stateId())
                    .when()
                    .get(ApiPaths.CRUD_STATE_BY_ID)
                    .then()
                    .statusCode(200)
                    .body("id", equalTo((int) ids.stateId()))
                    .body("active", equalTo(false));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("PATCH /api/crud/satellite-states/{id}")
    void patchSatelliteState() {
        String constellation = TestData.uniqueName("State");
        try {
            SatelliteIds ids = createTempSatellite(constellation);

            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .pathParam("id", ids.stateId())
                    .body(JsonBodies.updateSatelliteState(true))
                    .when()
                    .patch(ApiPaths.CRUD_STATE_BY_ID)
                    .then()
                    .statusCode(200)
                    .body("active", equalTo(true));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    private SatelliteIds createTempSatellite(String constellation) {
        TestData.createConstellation(baseUrl, constellation);
        return TestData.createImagingSatellite(baseUrl, constellation, TestData.uniqueName("Sat"));
    }
}
