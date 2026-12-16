
package com.skip.automation.tests.api;

import com.skip.automation.api.specifications.RequestSpecFactory;
import com.skip.automation.api.specifications.ResponseSpecFactory;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class MetadataApiTest {

    @Test(groups = {"api", "smoke"},
            description = "Verify supported vehicle types and shift zones")
    public void shouldReturnApplicationMetadata() {

        given()
                .spec(RequestSpecFactory.getRequestSpec())
                .when()
                .get("/meta")
                .then()
                .spec(ResponseSpecFactory.getResponseSpec(200))
                .body("vehicleTypes",
                        containsInAnyOrder("BIKE", "SCOOTER", "CAR"))
                .body("zones",
                        containsInAnyOrder("DOWNTOWN", "NORTH",
                                "SOUTH", "EAST", "WEST"));
    }
}
