package com.skip.automation.api.filters;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApiLoggingFilter implements Filter {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    public Response filter(
            FilterableRequestSpecification request,
            FilterableResponseSpecification responseSpec,
            FilterContext context) {

        String method = request.getMethod();
        String uri = request.getURI();

        Object requestBody = request.getBody();

        logger.info("API Request: {} {}", method, uri);

        if (requestBody != null) {
            logger.debug("Request Body: {}", requestBody);
        }

        String requestDetails = """
                Method: %s
                URL: %s
                
                Request Body:
                %s
                """.formatted(
                method,
                uri,
                requestBody == null
                        ? "No request body"
                        : requestBody.toString()
        );

        Allure.addAttachment(
                "Request - " + method + " " + uri,
                "text/plain",
                requestDetails,
                ".txt"
        );

        try {

            Response response =
                    context.next(request, responseSpec);

            String responseBody =
                    response.getBody().asString();

            logger.info(
                    "API Response: Status={}, Time={} ms",
                    response.getStatusCode(),
                    response.getTime());

            logger.debug("Response Body: {}", responseBody);

            String responseDetails = """
                    Status Code: %s
                    Response Time: %s ms
                    Content Type: %s
                    
                    Response Body:
                    %s
                    """.formatted(
                    response.getStatusCode(),
                    response.getTime(),
                    response.getContentType(),
                    responseBody
            );

            Allure.addAttachment(
                    "Response - " + method + " " + uri,
                    "text/plain",
                    responseDetails,
                    ".txt"
            );

            return response;

        } catch (RuntimeException e) {

            logger.error("API request execution failed", e);

            Allure.addAttachment(
                    "API Execution Error",
                    "text/plain",
                    e.toString(),
                    ".txt"
            );

            throw e;
        }
    }
}
