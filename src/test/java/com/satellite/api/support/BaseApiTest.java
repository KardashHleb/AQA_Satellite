package com.satellite.api.support;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;

public abstract class BaseApiTest {

    // RestAssured.filters() appends to a static global list, so it must run once per JVM, not before every test.
    static {
        RestAssured.filters(new AllureRestAssured());
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}
