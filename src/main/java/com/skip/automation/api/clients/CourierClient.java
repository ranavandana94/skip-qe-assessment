package com.skip.automation.api.clients;

import com.skip.automation.api.models.request.CourierRequest;
import com.skip.automation.api.specifications.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CourierClient {

    private static final String ENDPOINT = "/couriers";

    public Response createCourier(CourierRequest request) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .body(request)
                .when()
                .post(ENDPOINT);
    }

    public Response getCourier(long courierId) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .pathParam("id", courierId)
                .when()
                .get(ENDPOINT + "/{id}");
    }

    public Response deleteCourier(long courierId) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .pathParam("id", courierId)
                .when()
                .delete(ENDPOINT + "/{id}");
    }
}

