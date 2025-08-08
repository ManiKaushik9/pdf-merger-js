package com.qabuddy;

import org.json.JSONObject;
import java.util.Map;
import java.util.Optional;

// This is a mock controller to simulate the LMS backend.
// In a real application, this would be a Spring Boot @RestController.
public class LmsApiController {

    // Mocked downstream services. In a real app, these would be injected.
    private final EtaService etaService;
    private final GeoService geoService;

    public LmsApiController(EtaService etaService, GeoService geoService) {
        this.etaService = etaService;
        this.geoService = geoService;
    }

    // This method simulates the main API endpoint
    public MockApiResponse handleStoreRequest(Optional<String> serviceabilityHeader) {
        // --- Business Logic Simulation ---

        // 1. Get data from downstream services
        Map<String, Object> geoServiceResponse = geoService.getStoreServiceability();
        Map<String, Object> etaServiceResponse = etaService.getEtaServiceability();

        // 2. Aggregate data into a new 'storeServiceabilityView'
        JSONObject responseBody = new JSONObject();
        JSONObject storeServieableInfo = new JSONObject();
        JSONObject storeServiceabilityView = new JSONObject();

        // (Simplified aggregation logic for demonstration)
        storeServiceabilityView.put("d5da3809-1327-4050-b59b-43342ea74482", new JSONObject().put("storeConstruct", "PRIMARY_STORE"));
        storeServiceabilityView.put("38caa147-31a6-4fae-a5b6-1c21d1bbfa1d", new JSONObject().put("storeConstruct", "SECONDARY_STORE"));

        // 3. Handle Tertiary store ETA calculation
        // This is a simplified version of the logic described in the PRD.
        JSONObject tertiaryStore1 = new JSONObject().put("storeConstruct", "TERTIARY_STORE").put("etaInMinutes", 10);
        JSONObject tertiaryStore2 = new JSONObject().put("storeConstruct", "TERTIARY_STORE").put("etaInMinutes", 10); // Set to min(13, 10)
        storeServiceabilityView.put("8785ce3b-ca57-4033-af1e-46504def34d9", tertiaryStore1);
        storeServiceabilityView.put("73bfbb51-d67b-4eff-9a4f-37c044022f89", tertiaryStore2);

        storeServieableInfo.put("storeServiceabilityView", storeServiceabilityView);
        responseBody.put("storeServieableInfo", storeServieableInfo);

        // 4. Generate the 'store_serviceability' header
        String responseHeaderValue;
        if (serviceabilityHeader.isPresent() && isValidJson(serviceabilityHeader.get())) {
            // If header is present and valid, return it (or a modified one)
            responseHeaderValue = serviceabilityHeader.get();
        } else {
            // If header is missing or malformed, generate a new one.
            responseHeaderValue = createNewServiceabilityHeader();
        }

        return new MockApiResponse(200, responseBody.toString(), responseHeaderValue);
    }

    private String createNewServiceabilityHeader() {
        JSONObject headerJson = new JSONObject();
        headerJson.put("version", "v1");
        JSONObject data = new JSONObject();
        data.put("d5da3809-1327-4050-b59b-43342ea74482", new JSONObject().put("type", "PRIMARY_STORE"));
        headerJson.put("data", data);
        return headerJson.toString();
    }

    private boolean isValidJson(String json) {
        try {
            new JSONObject(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

// --- Mock service interfaces and response object ---

interface EtaService {
    Map<String, Object> getEtaServiceability();
}

interface GeoService {
    Map<String, Object> getStoreServiceability();
}

class MockApiResponse {
    final int status;
    final String body;
    final String serviceabilityHeader;

    MockApiResponse(int status, String body, String header) {
        this.status = status;
        this.body = body;
        this.serviceabilityHeader = header;
    }
}
