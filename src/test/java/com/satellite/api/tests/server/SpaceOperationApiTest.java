package com.satellite.api.tests.server;

import com.satellite.api.config.TestConfig;
import com.satellite.api.support.ApiPaths;
import com.satellite.api.support.BaseApiTest;
import com.satellite.api.support.JsonBodies;
import com.satellite.api.support.TestData;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;

@Epic("Server")
@Feature("Space operations")
class SpaceOperationApiTest extends BaseApiTest {

    private final String baseUrl = TestConfig.serverBaseUrl();

    @Test
    @DisplayName("GET /api/constellations")
    void getAllConstellations() {
        given()
                .baseUri(baseUrl)
                .when()
                .get(ApiPaths.CONSTELLATIONS)
                .then()
                .statusCode(200)
                .body("$", hasKey(ApiPaths.SEED_CONSTELLATION));
    }

    @Test
    @DisplayName("GET /api/constellations/{constellationName}")
    void getConstellationByName() {
        given()
                .baseUri(baseUrl)
                .pathParam("constellationName", ApiPaths.SEED_CONSTELLATION)
                .when()
                .get(ApiPaths.CONSTELLATION_BY_NAME)
                .then()
                .statusCode(200)
                .body("constellationName", equalTo(ApiPaths.SEED_CONSTELLATION));
    }

    @Test
    @DisplayName("GET /api/overview")
    void getOverview() {
        given()
                .baseUri(baseUrl)
                .when()
                .get(ApiPaths.OVERVIEW)
                .then()
                .statusCode(200)
                .body(containsString("Space Operation Center Overview"));
    }

    @Test
    @DisplayName("POST /api/add-satellites")
    void addSatellite() {
        String constellation = TestData.uniqueName("AddSat");
        TestData.createConstellation(baseUrl, constellation);
        String satellite = TestData.uniqueName("Sat");

        try {
            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .body(JsonBodies.addSatelliteImaging(constellation, satellite))
                    .when()
                    .post(ApiPaths.ADD_SATELLITES)
                    .then()
                    .statusCode(200)
                    .body(containsString("успешно"));
        } finally {
            TestData.deleteConstellation(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/missions")
    void executeMission() {
        given()
                .baseUri(baseUrl)
                .contentType(JSON)
                .body(JsonBodies.constellationMission(ApiPaths.SEED_CONSTELLATION))
                .when()
                .post(ApiPaths.MISSIONS)
                .then()
                .statusCode(200)
                .body(containsString("Миссия"));
    }

    @Test
    @DisplayName("POST /api/.../activate")
    void activateSatellite() {
        String constellation = TestData.uniqueName("Act");
        TestData.createConstellation(baseUrl, constellation);
        String satellite = TestData.uniqueName("Img");
        TestData.createImagingSatellite(baseUrl, constellation, satellite);

        try {
            given()
                    .baseUri(baseUrl)
                    .pathParam("constellationName", constellation)
                    .pathParam("satelliteName", satellite)
                    .when()
                    .post(ApiPaths.ACTIVATE_SATELLITE)
                    .then()
                    .statusCode(200)
                    .body(containsString("активирован"));
        } finally {
            TestData.deleteConstellation(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/.../deactivate")
    void deactivateSatellite() {
        String constellation = TestData.uniqueName("Deact");
        TestData.createConstellation(baseUrl, constellation);
        String satellite = TestData.uniqueName("Img");
        TestData.createImagingSatellite(baseUrl, constellation, satellite);

        try {
            given()
                    .baseUri(baseUrl)
                    .pathParam("constellationName", constellation)
                    .pathParam("satelliteName", satellite)
                    .when()
                    .post(ApiPaths.ACTIVATE_SATELLITE)
                    .then()
                    .statusCode(200);

            given()
                    .baseUri(baseUrl)
                    .pathParam("constellationName", constellation)
                    .pathParam("satelliteName", satellite)
                    .when()
                    .post(ApiPaths.DEACTIVATE_SATELLITE)
                    .then()
                    .statusCode(200)
                    .body(containsString("деактивирован"));
        } finally {
            TestData.deleteConstellation(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/.../photo")
    void takePhoto() {
        given()
                .baseUri(baseUrl)
                .pathParam("constellationName", ApiPaths.SEED_CONSTELLATION)
                .pathParam("satelliteName", ApiPaths.SEED_IMAGING_SATELLITE)
                .when()
                .post(ApiPaths.PHOTO)
                .then()
                .statusCode(200)
                .body(containsString("Снимок"));
    }

    @Test
    @DisplayName("POST /api/.../send-data")
    void sendData() {
        given()
                .baseUri(baseUrl)
                .pathParam("constellationName", ApiPaths.SEED_CONSTELLATION)
                .pathParam("satelliteName", ApiPaths.SEED_COMMUNICATION_SATELLITE)
                .queryParam("dataSize", 1.0)
                .when()
                .post(ApiPaths.SEND_DATA)
                .then()
                .statusCode(200)
                .body(containsString("Передано"));
    }
}
