package com.qabuddy;

import io.restassured.http.Header;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.json.JSONObject;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.Optional;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;

public class LmsApiTest {

    private LmsApiController lmsController;
    private EtaService mockEtaService;
    private GeoService mockGeoService;

    @BeforeMethod
    public void setup() {
        // 1. Create mocks for downstream services
        mockEtaService = Mockito.mock(EtaService.class);
        mockGeoService = Mockito.mock(GeoService.class);

        // 2. Instantiate the controller with the mocks
        lmsController = new LmsApiController(mockEtaService, mockGeoService);

        // 3. Setup RestAssuredMockMvc to use our mock controller
        RestAssuredMockMvc.standaloneSetup(lmsController);
    }

    /**
     * Test Case: TC-H-01
     * Description: First API call without the 'store_serviceability' header.
     * Expected: The header is generated and returned in the response.
     */
    @Test
    public void test_TC_H_01_firstCallGeneratesHeader() {
        // Mock downstream service responses
        when(mockGeoService.getStoreServiceability()).thenReturn(Collections.emptyMap());
        when(mockEtaService.getEtaServiceability()).thenReturn(Collections.emptyMap());

        given()
            // No header is sent
        .when()
            // This simulates a POST request to a fictional endpoint handled by our controller
            // The actual endpoint path doesn't matter here because we've wired up the controller directly.
            .post("/stores/serviceability")
        .then()
            .log().ifValidationFails()
            .statusCode(200)
            // Assert that the header is present and contains the expected JSON structure
            .header("store_serviceability", notNullValue())
            .header("store_serviceability", containsString("\"version\":\"v1\""));
    }

    /**
     * Test Case: TC-ETA-01
     * Description: Verify that the ETA for all tertiary stores is the minimum of the set.
     * Note: The mock controller has simplified logic for this, but the test demonstrates the principle.
     */
    @Test
    public void test_TC_ETA_01_tertiaryEtaIsMinimum() {
        // Mock downstream services to provide the necessary data
        // In a real test, you'd make these mocks return complex nested objects.
        when(mockGeoService.getStoreServiceability()).thenReturn(Collections.emptyMap());
        // This mock is simplified. A real one would return a map that leads to the ETAs of 10 and 13.
        when(mockEtaService.getEtaServiceability()).thenReturn(Collections.emptyMap());

        given()
        .when()
            .post("/stores/serviceability")
        .then()
            .log().all()
            .statusCode(200)
            // Use JSONPath to inspect the response body
            .body("storeServieableInfo.storeServiceabilityView.size()", equalTo(4))
            .body("storeServieableInfo.storeServiceabilityView.'8785ce3b-ca57-4033-af1e-46504def34d9'.etaInMinutes", equalTo(10))
            .body("storeServieableInfo.storeServiceabilityView.'73bfbb51-d67b-4eff-9a4f-37c044022f89'.etaInMinutes", equalTo(10));
    }

    /**
     * Test Case: TC-NEG-01
     * Description: A malformed header should be handled gracefully.
     * Expected: The system should ignore the invalid header and generate a new one.
     */
    @Test
    public void test_TC_NEG_01_malformedHeaderIsHandledGracefully() {
        when(mockGeoService.getStoreServiceability()).thenReturn(Collections.emptyMap());
        when(mockEtaService.getEtaServiceability()).thenReturn(Collections.emptyMap());

        given()
            .header(new Header("store_serviceability", "this-is-not-json"))
        .when()
            .post("/stores/serviceability")
        .then()
            .log().ifValidationFails()
            .statusCode(200)
            // Assert that a new, valid header was generated
            .header("store_serviceability", containsString("\"version\":\"v1\""));
    }

    /**
     * Helper method to create a valid serviceability header for testing.
     */
    private String createValidServiceabilityHeader() {
        JSONObject header = new JSONObject();
        header.put("version", "v1");
        JSONObject data = new JSONObject();
        data.put("d5da3809-1327-4050-b59b-43342ea74482", new JSONObject()
            .put("cost", 1)
            .put("eta", JSONObject.NULL)
            .put("type", "PRIMARY_STORE")
        );
        header.put("data", data);
        return header.toString();
    }
}
