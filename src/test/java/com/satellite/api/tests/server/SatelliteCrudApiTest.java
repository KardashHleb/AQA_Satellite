package com.satellite.api.tests.server;

import com.satellite.api.config.TestConfig;
import com.satellite.api.support.ApiPaths;
import com.satellite.api.support.BaseApiTest;
import com.satellite.api.support.SatelliteIds;
import com.satellite.api.support.TestData;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

@Epic("Server")
@Feature("CRUD satellites")
class SatelliteCrudApiTest extends BaseApiTest {

    private final String baseUrl = TestConfig.serverBaseUrl();

    @Test
    @DisplayName("GET /api/crud/satellites/by-constellation/{constellationName}")
    void listSatellitesByConstellation() {
        given()
                .baseUri(baseUrl)
                .pathParam("constellationName", ApiPaths.SEED_CONSTELLATION)
                .when()
                .get(ApiPaths.CRUD_SATELLITES_BY_CONSTELLATION)
                .then()
                .statusCode(200)
                .body("name", hasItem(ApiPaths.SEED_IMAGING_SATELLITE));
    }

    @Test
    @DisplayName("GET /api/crud/satellites/{id}")
    void getSatelliteById() {
        String constellation = TestData.uniqueName("GetSat");
        TestData.createConstellation(baseUrl, constellation);
        String satelliteName = TestData.uniqueName("Sat");
        SatelliteIds ids = TestData.createImagingSatellite(baseUrl, constellation, satelliteName);

        try {
            given()
                    .baseUri(baseUrl)
                    .pathParam("id", ids.satelliteId())
                    .when()
                    .get(ApiPaths.CRUD_SATELLITE_BY_ID)
                    .then()
                    .statusCode(200)
                    .body("id", equalTo((int) ids.satelliteId()))
                    .body("name", equalTo(satelliteName));
        } finally {
            TestData.deleteConstellation(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/crud/satellites")
    void createSatellite() {
        String constellation = TestData.uniqueName("PostSat");
        TestData.createConstellation(baseUrl, constellation);
        String satelliteName = TestData.uniqueName("Sat");

        try {
            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .body(com.satellite.api.support.JsonBodies.addSatelliteImaging(constellation, satelliteName))
                    .when()
                    .post(ApiPaths.CRUD_SATELLITES)
                    .then()
                    .statusCode(201)
                    .body("name", equalTo(satelliteName));
        } finally {
            TestData.deleteConstellation(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("DELETE /api/crud/satellites/{id}")
    void deleteSatellite() {
        String constellation = TestData.uniqueName("DelSat");
        TestData.createConstellation(baseUrl, constellation);
        SatelliteIds ids = TestData.createImagingSatellite(baseUrl, constellation, TestData.uniqueName("Sat"));

        given()
                .baseUri(baseUrl)
                .pathParam("id", ids.satelliteId())
                .when()
                .delete(ApiPaths.CRUD_SATELLITE_BY_ID)
                .then()
                .statusCode(204);

        TestData.deleteConstellation(baseUrl, constellation);
    }
}
