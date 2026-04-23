package com.kevin.qa;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.junit.jupiter.api.*;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeApiTest {
    static Playwright playwright;
    static APIRequestContext request;

    @BeforeAll
    static void setup() {
        playwright = Playwright.create();
        // Set Base URL for the API context
        request = playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL("https://dummy.restapiexample.com"));
    }

    @Test
    @DisplayName("Create Employee Record Assertion")
    void createEmployeeTest() {
        // 1. Setup the Body Data
        Map<String, String> bodyData = new HashMap<>();
        bodyData.put("name", "test");
        bodyData.put("salary", "123");
        bodyData.put("age", "23");

        // 2. Execute POST Request
        APIResponse response = request.post("/api/v1/create",
                RequestOptions.create().setData(bodyData));

        // 3. Status Code Assertion
        assertEquals(200, response.status(), "Status should be 200");

        // 4. Parse JSON Response
        JsonObject jsonResponse = JsonParser.parseString(response.text()).getAsJsonObject();
        System.out.println("Full Response: " + jsonResponse);

        // 5. Assert "status" and "message"
        assertEquals("success", jsonResponse.get("status").getAsString());
        assertEquals("Successfully! Record has been added.", jsonResponse.get("message").getAsString());

        // 6. Assert "data" fields
        JsonObject data = jsonResponse.getAsJsonObject("data");
        assertEquals("test", data.get("name").getAsString());
        assertEquals("123", data.get("salary").getAsString());
        assertEquals("23", data.get("age").getAsString());

        // Assert ID exists
        assertTrue(data.has("id"), "Response should contain an ID field");
    }

    @AfterAll
    static void tearDown() {
        if (request != null) request.dispose();
        if (playwright != null) playwright.close();
    }
}
