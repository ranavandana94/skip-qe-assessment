package com.skip.automation.base;

import com.skip.automation.api.clients.BookingClient;
import com.skip.automation.api.clients.CourierClient;
import com.skip.automation.api.clients.ShiftClient;
import com.skip.automation.api.models.response.CourierResponse;
import com.skip.automation.api.models.response.ShiftResponse;
import com.skip.automation.api.specifications.ResponseSpecFactory;
import com.skip.automation.testdata.TestDataFactory;

public class BaseApiTest {

    protected final CourierClient courierClient = new CourierClient();
    protected final ShiftClient shiftClient = new ShiftClient();
    protected final BookingClient bookingClient = new BookingClient();

    protected CourierResponse createCourier(boolean active) {

        return courierClient
                .createCourier(TestDataFactory.createCourier(active))
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(201))
                .extract()
                .as(CourierResponse.class);
    }

    protected ShiftResponse createShift(int capacity) {

        return shiftClient
                .createShift(TestDataFactory.createShift(capacity))
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(201))
                .extract()
                .as(ShiftResponse.class);
    }
}

