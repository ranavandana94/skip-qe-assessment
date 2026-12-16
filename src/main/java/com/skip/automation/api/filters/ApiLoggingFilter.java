package com.skip.automation.api.filters;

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

        logger.info("API Request: {} {}",
                request.getMethod(), request.getURI());

        if (request.getBody() != null) {
            logger.debug("Request Body: {}",
                    (Object) request.getBody());
        }

        try {
            Response response = context.next(request, responseSpec);

            logger.info("API Response: Status={}, Time={} ms",
                    response.getStatusCode(), response.getTime());

            logger.debug("Response Body: {}",
                    response.getBody().asString());

            return response;

        } catch (RuntimeException e) {
            logger.error("API request execution failed", e);
            throw e;
        }
    }
}

