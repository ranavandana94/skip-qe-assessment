package com.skip.automation.api.specifications;

import com.skip.automation.config.ConfigManager;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

import static org.hamcrest.Matchers.lessThan;

public final class ResponseSpecFactory {

    private ResponseSpecFactory() {
    }

    public static ResponseSpecification getResponseSpec(
            int statusCode) {

        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(
                        (long) ConfigManager.getInt(
                                "api.response.threshold.ms")))
                .build();
    }
}
