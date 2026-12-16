package com.skip.automation.api.specifications;

import com.skip.automation.api.filters.ApiLoggingFilter;
import com.skip.automation.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecFactory {

    private RequestSpecFactory() {
    }

    public static RequestSpecification getRequestSpec() {

        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.get("api.base.url"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(RestAssuredConfig.config()
                        .httpClient(HttpClientConfig.httpClientConfig()
                                .setParam("http.connection.timeout",
                                        ConfigManager.getInt("api.connection.timeout.ms"))
                                .setParam("http.socket.timeout",
                                        ConfigManager.getInt("api.read.timeout.ms"))))
                                .addFilter(new ApiLoggingFilter())
                .build();
    }
}
