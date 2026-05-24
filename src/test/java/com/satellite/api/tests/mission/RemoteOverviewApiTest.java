package com.satellite.api.tests.mission;

import com.satellite.api.config.TestConfig;
import com.satellite.api.support.ApiPaths;
import com.satellite.api.support.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@Epic("Mission service")
@Feature("Gateway")
class RemoteOverviewApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /api/remote/overview")
    void getRemoteOverview() {
        given()
                .baseUri(TestConfig.missionBaseUrl())
                .when()
                .get(ApiPaths.REMOTE_OVERVIEW)
                .then()
                .statusCode(200)
                .body(containsString("Space Operation Center Overview"));
    }
}
