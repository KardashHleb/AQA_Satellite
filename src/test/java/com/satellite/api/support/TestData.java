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
        var response = given()
                .baseUri(baseUrl)
                .contentType(JSON)
                .body(JsonBodies.addSatelliteImaging(constellationName, satelliteName))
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

    public static void deleteConstellation(String baseUrl, String constellationName) {
        given()
                .baseUri(baseUrl)
                .when()
                .delete(ApiPaths.CRUD_CONSTELLATION_BY_NAME, constellationName)
                .then()
                .statusCode(204);
    }

    public static void deleteSatellite(String baseUrl, long satelliteId) {
        given()
                .baseUri(baseUrl)
                .when()
                .delete(ApiPaths.CRUD_SATELLITE_BY_ID, satelliteId)
                .then()
                .statusCode(204);
    }
}
