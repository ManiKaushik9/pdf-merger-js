package com.qabuddy;

import org.json.JSONObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LmsApiController {

    @PostMapping("/generate-tests") // Changed endpoint to be more descriptive
    public ResponseEntity<String> handleStoreRequest(@RequestBody(required = false) String requirementsText) {

        if (requirementsText == null || requirementsText.trim().isEmpty()) {
            requirementsText = "No requirements provided. Using sample data.";
        }

        // --- Mock Test Generation Logic ---
        // In a real application, a more sophisticated service would analyze the requirementsText.
        // For now, we will return a combination of the input and some hardcoded test data.

        String generatedTestCases = generateMockTestCases(requirementsText);
        String generatedTestCode = generateMockTestCode();

        JSONObject responseJson = new JSONObject();
        responseJson.put("testCases", generatedTestCases);
        responseJson.put("testCode", generatedTestCode);

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.setContentType(MediaType.APPLICATION_JSON);

        return new ResponseEntity<>(responseJson.toString(), responseHeaders, HttpStatus.OK);
    }

    private String generateMockTestCases(String requirements) {
        return "# Test Cases for Tertiary Store Serviceability Feature\n\n" +
               "Based on requirements:\n" +
               "```\n" + requirements + "\n```\n\n" +
               "## Group 1: `store_serviceability` Header Handling\n\n" +
               "| Test Case ID | Description |\n" +
               "| :--- | :--- |\n" +
               "| **TC-H-01** | **First API Call (Header Generation):** Simulate a client making an initial call without the header. |\n" +
               "| **TC-H-02** | **Subsequent API Call (Header Passthrough):** Simulate a call with a valid header. |\n";
    }

    private String generateMockTestCode() {
        return "package com.qabuddy;\n\n" +
               "import static io.restassured.RestAssured.given;\n" +
               "import org.junit.Test;\n\n" +
               "public class GeneratedApiTest {\n\n" +
               "    @Test\n" +
               "    public void test_firstCallGeneratesHeader() {\n" +
               "        given()\n" +
               "        .when()\n" +
               "            .post(\"/stores/serviceability\")\n" +
               "        .then()\n" +
               "            .statusCode(200)\n" +
               "            .header(\"store_serviceability\", notNullValue());\n" +
               "    }\n" +
               "}";
    }
}
