package com.satellite.api.support;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.notNullValue;

public final class TestData {

    private TestData() {
    }

    public static String uniqueName(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    public static void createConstellation(String baseUrl, String constellationName) {
        given()
                .baseUri(baseUrl)
                .contentType(JSON)
                .body(JsonBodies.createConstellation(constellationName))
                .when()
                .post(ApiPaths.CRUD_CONSTELLATIONS)
                .then()
                .statusCode(201);
    }

    public static SatelliteIds createImagingSatellite(String baseUrl, String constellationName, String satelliteName) {
        return createSatellite(baseUrl, JsonBodies.addSatelliteImaging(constellationName, satelliteName));
    }

    public static SatelliteIds createCommunicationSatellite(String baseUrl, String constellationName,
                                                            String satelliteName) {
        return createSatellite(baseUrl, JsonBodies.addSatelliteCommunication(constellationName, satelliteName));
    }

    public static void activateSatellite(String baseUrl, String constellationName, String satelliteName) {
        given()
                .baseUri(baseUrl)
                .pathParam("constellationName", constellationName)
                .pathParam("satelliteName", satelliteName)
                .when()
                .post(ApiPaths.ACTIVATE_SATELLITE)
                .then()
                .statusCode(200);
    }

    /**
     * Cleanup for finally blocks: deletes the constellation (and its satellites) without asserting the status,
     * so a failed cleanup never hides the real test failure and a missing constellation is not an error.
     */
    public static void deleteConstellationQuietly(String baseUrl, String constellationName) {
        given()
                .baseUri(baseUrl)
                .when()
                .delete(ApiPaths.CRUD_CONSTELLATION_BY_NAME, constellationName);
    }

    private static SatelliteIds createSatellite(String baseUrl, String body) {
        var response = given()
                .baseUri(baseUrl)
                .contentType(JSON)
                .body(body)
                .when()
                .post(ApiPaths.CRUD_SATELLITES)
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("energy.id", notNullValue())
                .body("state.id", notNullValue())
                .extract()
                .response();

        return new SatelliteIds(
                response.jsonPath().getLong("id"),
                response.jsonPath().getLong("energy.id"),
                response.jsonPath().getLong("state.id")
        );
    }
}
