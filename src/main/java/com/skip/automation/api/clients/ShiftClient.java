package com.skip.automation.api.clients;

import com.skip.automation.api.models.request.ShiftRequest;
import com.skip.automation.api.specifications.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ShiftClient {

    private static final String ENDPOINT = "/shifts";

    public Response createShift(ShiftRequest request) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .body(request)
                .when()
                .post(ENDPOINT);
    }

    public Response getShift(long shiftId) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .pathParam("id", shiftId)
                .when()
                .get(ENDPOINT + "/{id}");
    }

    public Response deleteShift(long shiftId) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .pathParam("id", shiftId)
                .when()
                .delete(ENDPOINT + "/{id}");
    }
}
