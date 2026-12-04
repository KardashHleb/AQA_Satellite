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

/**
 * Operations that change satellite state (missions, photo, send-data, activation) run on temporary
 * constellations, so the shared seed data stays untouched between runs.
 */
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
    @DisplayName("GET /api/constellations/{constellationName} - 404 for an unknown constellation")
    void getUnknownConstellationReturns404() {
        given()
                .baseUri(baseUrl)
                .pathParam("constellationName", TestData.uniqueName("Missing"))
                .when()
                .get(ApiPaths.CONSTELLATION_BY_NAME)
                .then()
                .statusCode(404);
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
        String satellite = TestData.uniqueName("Sat");

        try {
            TestData.createConstellation(baseUrl, constellation);

            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .body(JsonBodies.addSatelliteImaging(constellation, satellite))
                    .when()
                    .post(ApiPaths.ADD_SATELLITES)
                    .then()
                    .statusCode(200)
                    .body(containsString("Satellite added to constellation " + constellation));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/missions")
    void executeMission() {
        String constellation = TestData.uniqueName("Mission");
        String satellite = TestData.uniqueName("Img");

        try {
            TestData.createConstellation(baseUrl, constellation);
            TestData.createImagingSatellite(baseUrl, constellation, satellite);
            TestData.activateSatellite(baseUrl, constellation, satellite);

            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .body(JsonBodies.constellationMission(constellation))
                    .when()
                    .post(ApiPaths.MISSIONS)
                    .then()
                    .statusCode(200)
                    .body(containsString("Mission for constellation " + constellation + " completed"));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/.../activate")
    void activateSatellite() {
        String constellation = TestData.uniqueName("Act");
        String satellite = TestData.uniqueName("Img");

        try {
            TestData.createConstellation(baseUrl, constellation);
            TestData.createImagingSatellite(baseUrl, constellation, satellite);

            given()
                    .baseUri(baseUrl)
                    .pathParam("constellationName", constellation)
                    .pathParam("satelliteName", satellite)
                    .when()
                    .post(ApiPaths.ACTIVATE_SATELLITE)
                    .then()
                    .statusCode(200)
                    .body(containsString("Satellite " + satellite + " activated"));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/.../activate - 404 for an unknown satellite")
    void activateUnknownSatelliteReturns404() {
        given()
                .baseUri(baseUrl)
                .pathParam("constellationName", ApiPaths.SEED_CONSTELLATION)
                .pathParam("satelliteName", TestData.uniqueName("Missing"))
                .when()
                .post(ApiPaths.ACTIVATE_SATELLITE)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("POST /api/.../deactivate")
    void deactivateSatellite() {
        String constellation = TestData.uniqueName("Deact");
        String satellite = TestData.uniqueName("Img");

        try {
            TestData.createConstellation(baseUrl, constellation);
            TestData.createImagingSatellite(baseUrl, constellation, satellite);
            TestData.activateSatellite(baseUrl, constellation, satellite);

            given()
                    .baseUri(baseUrl)
                    .pathParam("constellationName", constellation)
                    .pathParam("satelliteName", satellite)
                    .when()
                    .post(ApiPaths.DEACTIVATE_SATELLITE)
                    .then()
                    .statusCode(200)
                    .body(containsString("Satellite " + satellite + " deactivated"));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/.../photo")
    void takePhoto() {
        String constellation = TestData.uniqueName("Photo");
        String satellite = TestData.uniqueName("Img");

        try {
            TestData.createConstellation(baseUrl, constellation);
            TestData.createImagingSatellite(baseUrl, constellation, satellite);
            TestData.activateSatellite(baseUrl, constellation, satellite);

            given()
                    .baseUri(baseUrl)
                    .pathParam("constellationName", constellation)
                    .pathParam("satelliteName", satellite)
                    .when()
                    .post(ApiPaths.PHOTO)
                    .then()
                    .statusCode(200)
                    .body(containsString("Photo taken by satellite " + satellite));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }

    @Test
    @DisplayName("POST /api/.../photo - 400 for a communication satellite")
    void takePhotoWithCommunicationSatelliteReturns400() {
        // The type check rejects the request before any state change, so the seed satellite is safe to use.
        given()
                .baseUri(baseUrl)
                .pathParam("constellationName", ApiPaths.SEED_CONSTELLATION)
                .pathParam("satelliteName", ApiPaths.SEED_COMMUNICATION_SATELLITE)
                .when()
                .post(ApiPaths.PHOTO)
                .then()
                .statusCode(400)
                .body(containsString("is not an imaging satellite"));
    }

    @Test
    @DisplayName("POST /api/.../send-data")
    void sendData() {
        String constellation = TestData.uniqueName("Send");
        String satellite = TestData.uniqueName("Comm");

        try {
            TestData.createConstellation(baseUrl, constellation);
            TestData.createCommunicationSatellite(baseUrl, constellation, satellite);
            TestData.activateSatellite(baseUrl, constellation, satellite);

            given()
                    .baseUri(baseUrl)
                    .pathParam("constellationName", constellation)
                    .pathParam("satelliteName", satellite)
                    .queryParam("dataSize", 1.0)
                    .when()
                    .post(ApiPaths.SEND_DATA)
                    .then()
                    .statusCode(200)
                    .body(containsString("Sent 1.0 GB of data via satellite " + satellite));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, constellation);
        }
    }
}
