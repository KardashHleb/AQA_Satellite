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
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

@Epic("Server")
@Feature("CRUD constellations")
class ConstellationCrudApiTest extends BaseApiTest {

    private final String baseUrl = TestConfig.serverBaseUrl();

    @Test
    @DisplayName("GET /api/crud/constellations")
    void listConstellations() {
        given()
                .baseUri(baseUrl)
                .when()
                .get(ApiPaths.CRUD_CONSTELLATIONS)
                .then()
                .statusCode(200)
                .body("constellationName", hasItem(ApiPaths.SEED_CONSTELLATION));
    }

    @Test
    @DisplayName("GET /api/crud/constellations/{name}")
    void getConstellation() {
        given()
                .baseUri(baseUrl)
                .pathParam("name", ApiPaths.SEED_CONSTELLATION)
                .when()
                .get(ApiPaths.CRUD_CONSTELLATION_BY_NAME)
                .then()
                .statusCode(200)
                .body("constellationName", equalTo(ApiPaths.SEED_CONSTELLATION));
    }

    @Test
    @DisplayName("GET /api/crud/constellations/{name} - 404 for an unknown constellation")
    void getUnknownConstellationReturns404() {
        given()
                .baseUri(baseUrl)
                .pathParam("name", TestData.uniqueName("Missing"))
                .when()
                .get(ApiPaths.CRUD_CONSTELLATION_BY_NAME)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("POST /api/crud/constellations")
    void createConstellation() {
        String name = TestData.uniqueName("CrudConst");
        try {
            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .body(JsonBodies.createConstellation(name))
                    .when()
                    .post(ApiPaths.CRUD_CONSTELLATIONS)
                    .then()
                    .statusCode(201)
                    .body("constellationName", equalTo(name));
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, name);
        }
    }

    @Test
    @DisplayName("POST /api/crud/constellations - 400 for a blank name")
    void createConstellationWithBlankNameReturns400() {
        given()
                .baseUri(baseUrl)
                .contentType(JSON)
                .body(JsonBodies.createConstellation(""))
                .when()
                .post(ApiPaths.CRUD_CONSTELLATIONS)
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("POST /api/crud/constellations - 409 for a duplicate name")
    void createDuplicateConstellationReturns409() {
        given()
                .baseUri(baseUrl)
                .contentType(JSON)
                .body(JsonBodies.createConstellation(ApiPaths.SEED_CONSTELLATION))
                .when()
                .post(ApiPaths.CRUD_CONSTELLATIONS)
                .then()
                .statusCode(409);
    }

    @Test
    @DisplayName("PUT /api/crud/constellations/{name}")
    void renameConstellation() {
        String original = TestData.uniqueName("RenameFrom");
        String renamed = TestData.uniqueName("RenameTo");

        try {
            TestData.createConstellation(baseUrl, original);

            given()
                    .baseUri(baseUrl)
                    .contentType(JSON)
                    .pathParam("name", original)
                    .body(JsonBodies.renameConstellation(renamed))
                    .when()
                    .put(ApiPaths.CRUD_CONSTELLATION_BY_NAME)
                    .then()
                    .statusCode(200)
                    .body("constellationName", equalTo(renamed));
        } finally {
            // Only one of the two names exists, depending on whether the rename succeeded.
            TestData.deleteConstellationQuietly(baseUrl, original);
            TestData.deleteConstellationQuietly(baseUrl, renamed);
        }
    }

    @Test
    @DisplayName("DELETE /api/crud/constellations/{name}")
    void deleteConstellation() {
        String name = TestData.uniqueName("DelConst");

        try {
            TestData.createConstellation(baseUrl, name);

            given()
                    .baseUri(baseUrl)
                    .pathParam("name", name)
                    .when()
                    .delete(ApiPaths.CRUD_CONSTELLATION_BY_NAME)
                    .then()
                    .statusCode(204);
        } finally {
            TestData.deleteConstellationQuietly(baseUrl, name);
        }
    }
}
