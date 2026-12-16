package com.skip.automation.api.clients;

import com.skip.automation.api.models.request.BookingRequest;
import com.skip.automation.api.specifications.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BookingClient {

    private static final String ENDPOINT = "/bookings";

    public Response createBooking(BookingRequest request) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .body(request)
                .when()
                .post(ENDPOINT);
    }

    public Response getBooking(long bookingId) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .pathParam("id", bookingId)
                .when()
                .get(ENDPOINT + "/{id}");
    }

    public Response cancelBooking(long bookingId) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .pathParam("id", bookingId)
                .when()
                .post(ENDPOINT + "/{id}/cancel");
    }

    public Response getBookingsByShift(long shiftId) {

        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .queryParam("shiftId", shiftId)
                .when()
                .get(ENDPOINT);
    }
}

