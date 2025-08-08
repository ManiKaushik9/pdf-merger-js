# Test Cases for Tertiary Store Serviceability Feature

This document outlines the test cases for the new Tertiary Store feature in the LMS backend.

---

### Group 1: `store_serviceability` Header Handling

| Test Case ID | Description | Expected Result |
| :--- | :--- | :--- |
| **TC-H-01** | **First API Call (Header Generation):** Simulate a client making an initial call to the LMS endpoint without the `store_serviceability` header. | 1. The API response should be successful (200 OK).<br>2. The response headers should include the new `store_serviceability` header.<br>3. The header content should be a valid stringified JSON with `version` and `data` fields. |
| **TC-H-02** | **Subsequent API Call (Header Passthrough):** Simulate a client making a call with a valid `store_serviceability` header, assuming no underlying data has changed. | 1. The API response should be successful.<br>2. The `store_serviceability` header returned in the response should be identical to the one sent in the request. |
| **TC-H-03**| **Header Modification:** Simulate a scenario where a downstream ETA service provides a new ETA for a store. | 1. The `store_serviceability` header in the response should be updated to reflect the new ETA value. |
| **TC-H-04**| **Header JSON Structure Validation:** On any call that returns the header, validate its structure. | 1. The header must be a stringified JSON.<br>2. The parsed JSON must contain a top-level `version` key.<br>3. The parsed JSON must contain a top-level `data` key, which is a map (JSON object). |
| **TC-H-05**| **Header Data Map Validation:** Validate the contents of the `data` map within the header. | 1. Each key in the `data` map must be a valid store ID (UUID).<br>2. Each value must be an object containing `cost` (Number), `eta` (Number or null), and `type` (String enum: `PRIMARY_STORE`, `SECONDARY_STORE`, `TERTIARY_STORE`). |

---

### Group 2: `storeServiceabilityView` Response Body

| Test Case ID | Description | Expected Result |
| :--- | :--- | :--- |
| **TC-SV-01** | **Field Presence:** Check for the presence of the new `storeServiceabilityView` field. | 1. The response body should contain the `storeServieableInfo` object.<br>2. Inside `storeServieableInfo`, the `storeServiceabilityView` object must be present. |
| **TC-SV-02** | **Data Aggregation:** Verify that the data in `storeServiceabilityView` is a correct aggregation of the (mocked) responses from the geo-serviceability and ETA services. | 1. For each store ID, the fields `serviceable`, `storeConstruct`, `isNightlyStore`, `deliverableSubtype`, and `isDeliverable` should match the data from the underlying services. |
| **TC-SV-03** | **Inclusion of All Store Types:** Verify that `storeServiceabilityView` contains entries for all relevant store types. | 1. The map should contain entries for PRIMARY, SECONDARY, and the new TERTIARY stores that are deemed serviceable. |
| **TC-SV-04** | **Legacy Field Integrity:** Verify that the older store serviceability fields are not modified. | 1. The `storeServiceableResponse` and `storeServiceableResponseV2` fields should still be present in the response.<br>2. These legacy fields should **not** contain any information about TERTIARY stores. |

---

### Group 3: Tertiary Store ETA & Fallback Logic

| Test Case ID | Description | Expected Result |
| :--- | :--- | :--- |
| **TC-ETA-01** | **Minimum ETA Calculation:** Provide two tertiary stores with different ETAs (e.g., T1=15 mins, T2=10 mins). | 1. In `storeServiceabilityView`, the `etaInMinutes` for **both** T1 and T2 should be 10 (the minimum value).<br>2. The same minimum ETA should be reflected in the `etaServiceableInfo` array. |
| **TC-ETA-02** | **Fallback to Tertiary ETA:** Simulate a scenario where the Primary store is **unserviceable**, but tertiary stores are serviceable. | 1. The primary ETA used for display on the product card (or equivalent high-level ETA) should be the minimum ETA from the available tertiary stores. |
| **TC-ETA-03** | **Single Tertiary Store:** Scenario with only one serviceable tertiary store. | 1. The `etaInMinutes` for that tertiary store should be its own ETA. |
| **TC-ETA-04** | **Primary Store Serviceable:** Simulate a scenario where the Primary store is **serviceable**. | 1. The primary ETA should be determined by the Primary store's own ETA, not the tertiary stores. |

---

### Group 4: Edge Cases and Negative Scenarios

| Test Case ID | Description | Expected Result |
| :--- | :--- | :--- |
| **TC-NEG-01** | **Malformed Header:** Send a request with a `store_serviceability` header that is not a valid JSON string. | 1. The system should handle the error gracefully, likely by ignoring the invalid header and proceeding as if no header was sent (see TC-H-01).<br>2. The API should return a 200 OK response with a newly generated header. |
| **TC-NEG-02** | **Header with Missing Fields:** Send a valid JSON header but with missing keys (e.g., no `version` key, or a store object missing the `type` key). | 1. The system should reject the invalid header and generate a new one. Robust validation should be in place. |
| **TC-NEG-03** | **No Serviceable Stores:** Simulate a scenario where Primary, Secondary, and all Tertiary stores are unserviceable. | 1. The `storeServiceabilityView` should be empty or reflect that all stores are unserviceable.<br>2. The API should clearly indicate that no stores are available. |
| **TC-NEG-04** | **Downstream Service Failure:** Simulate a scenario where the ETA service fails to provide a response. | 1. The `eta` and `etaInMinutes` fields for the affected stores should be null or reflect the unavailability.<br>2. The system should not crash and should return a valid response structure. |
