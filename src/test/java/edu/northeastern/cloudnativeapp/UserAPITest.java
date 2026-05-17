package edu.northeastern.cloudnativeapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.northeastern.cloudnativeapp.entity.UserEntity;
import edu.northeastern.cloudnativeapp.entity.VerificationTokenEntity;
import edu.northeastern.cloudnativeapp.repository.UserRepository;
import edu.northeastern.cloudnativeapp.repository.VerificationTokenRepository;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.*;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserAPITest {

    @LocalServerPort
    private int port;

    // ── Inject repositories so we can verify DB state directly ───────────────
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VerificationTokenRepository tokenRepository;


    private String baseUrl;
    private CloseableHttpClient httpClient;
    private ObjectMapper objectMapper;

    private final String BASE_PATH = "/v1/user";
    private final String EMAIL = "testuser" + System.currentTimeMillis() + "@example.com";
    private final String PASSWORD = "Password123!";

    @BeforeAll
    void setup() {
        baseUrl = "http://localhost:" + port;
        httpClient = HttpClients.createDefault();
        objectMapper = new ObjectMapper();
    }

    @AfterAll
     void tearDown() throws IOException {
        if (httpClient != null) {
            httpClient.close();
        }
    }

    private String getBasicAuthHeader(String email, String password) {
        String auth = email + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(
                auth.getBytes(StandardCharsets.UTF_8));
    }

    // ── Helper: directly mark user as verified in DB ──────────────────────────
    // Bypasses the email flow so tests don't depend on SNS/Lambda/SendGrid
    private void forceVerifyUser(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setVerified(true);
            userRepository.save(user);
        });
    }

    // ── Helper: create a valid token directly in DB ───────────────────────────
    private String createTokenForUser(String email) {
        String token = UUID.randomUUID().toString();
        VerificationTokenEntity t = new VerificationTokenEntity();
        t.setToken(token);
        t.setEmail(email);
        t.setExpiresAt(Instant.now().plusSeconds(120));
        t.setUsed(false);
        tokenRepository.save(t);
        return token;
    }

    /* =====================================================
       A. POSITIVE TEST CASES
       ===================================================== */

    // ── Test 1: Create user successfully ──────────────────────────────────────
    @Test
    @Order(1)
    @DisplayName("POST /v1/user/ - Create user successfully")
    void createUser_success() throws IOException {
        HttpPost request = new HttpPost(baseUrl + BASE_PATH + "/");
        request.setHeader("Content-Type", "application/json");

        String jsonBody = String.format("""
                {
                  "username": "%s",
                  "password": "%s",
                  "first_name": "Test",
                  "last_name": "User"
                }
                """, EMAIL, PASSWORD);

        request.setEntity(new StringEntity(jsonBody));

        HttpResponse response = httpClient.execute(request);
        int statusCode = response.getStatusLine().getStatusCode();
        assertEquals(201, statusCode, "Expected 201 Created");

        String responseBody = EntityUtils.toString(response.getEntity());
        JsonNode jsonNode = objectMapper.readTree(responseBody);

        assertEquals(EMAIL, jsonNode.get("username").asText());
        assertEquals("Test", jsonNode.get("first_name").asText());
        assertEquals("User", jsonNode.get("last_name").asText());
        assertNotNull(jsonNode.get("id"));
        assertNotNull(jsonNode.get("account_created"));
        assertNotNull(jsonNode.get("account_updated"));
        assertFalse(jsonNode.has("password"), "Password should not be in response");
    }

    // ── Test 2: Unverified user gets 403 ─────────────────────────────────────
    @Test
    @Order(2)
    @DisplayName("GET /v1/user/self - Unverified user gets 403")
    void getSelf_unverified_returns403() throws IOException {
        HttpGet request = new HttpGet(baseUrl + BASE_PATH + "/self");
        request.setHeader("Authorization", getBasicAuthHeader(EMAIL, PASSWORD));

        HttpResponse response = httpClient.execute(request);
        assertEquals(403, response.getStatusLine().getStatusCode(),
                "Expected 403 Forbidden for unverified user");
    }

    // ── Test 3: Verify token works ────────────────────────────────────────────
    @Test
    @Order(3)
    @DisplayName("GET /v1/user/verify - Valid token verifies user successfully")
    void verifyEmail_success() throws IOException {
        // Create a valid token directly in DB — no need for real email flow
        String token = createTokenForUser(EMAIL);

        HttpGet request = new HttpGet(
                baseUrl + BASE_PATH + "/verify?email="
                        + EMAIL + "&token=" + token);

        HttpResponse response = httpClient.execute(request);
        assertEquals(200, response.getStatusLine().getStatusCode(),
                "Expected 200 OK for valid token");

        // Confirm user is now verified in DB
        UserEntity user = userRepository.findByEmail(EMAIL).orElseThrow();
        assertTrue(user.isVerified(), "User should be verified in DB after token use");
    }

    // ── Test 4: Get self after verification ───────────────────────────────────
    @Test
    @Order(4)
    @DisplayName("GET /v1/user/self - Verified user gets 200")
    void getSelf_verified_success() throws IOException {
        // User was verified in Test 3 — no extra setup needed
        HttpGet request = new HttpGet(baseUrl + BASE_PATH + "/self");
        request.setHeader("Authorization", getBasicAuthHeader(EMAIL, PASSWORD));

        HttpResponse response = httpClient.execute(request);
        assertEquals(200, response.getStatusLine().getStatusCode(),
                "Expected 200 OK for verified user");

        String responseBody = EntityUtils.toString(response.getEntity());
        JsonNode jsonNode = objectMapper.readTree(responseBody);

        assertEquals(EMAIL, jsonNode.get("username").asText());
        assertEquals("Test", jsonNode.get("first_name").asText());
        assertEquals("User", jsonNode.get("last_name").asText());
        assertFalse(jsonNode.has("password"), "Password should not be in response");
    }

    // ── Test 5: Update first_name and last_name ───────────────────────────────
    @Test
    @Order(5)
    @DisplayName("PUT /v1/user/self - Update first_name and last_name")
    void updateSelf_success() throws IOException {
        HttpPut request = new HttpPut(baseUrl + BASE_PATH + "/self");
        request.setHeader("Authorization", getBasicAuthHeader(EMAIL, PASSWORD));
        request.setHeader("Content-Type", "application/json");

        request.setEntity(new StringEntity("""
                {
                  "first_name": "Updated",
                  "last_name": "Name"
                }
                """));

        HttpResponse response = httpClient.execute(request);
        assertEquals(204, response.getStatusLine().getStatusCode(),
                "Expected 204 No Content");

        // Verify the update by calling GET /self
        HttpGet getRequest = new HttpGet(baseUrl + BASE_PATH + "/self");
        getRequest.setHeader("Authorization", getBasicAuthHeader(EMAIL, PASSWORD));

        HttpResponse getResponse = httpClient.execute(getRequest);
        String responseBody = EntityUtils.toString(getResponse.getEntity());
        JsonNode jsonNode = objectMapper.readTree(responseBody);

        assertEquals("Updated", jsonNode.get("first_name").asText());
        assertEquals("Name", jsonNode.get("last_name").asText());
    }

    // ── Test 6: Update password ───────────────────────────────────────────────
    @Test
    @Order(6)
    @DisplayName("PUT /v1/user/self - Update password")
    void updatePassword_success() throws IOException {
        String newPassword = "NewPassword456!";

        HttpPut request = new HttpPut(baseUrl + BASE_PATH + "/self");
        request.setHeader("Authorization", getBasicAuthHeader(EMAIL, PASSWORD));
        request.setHeader("Content-Type", "application/json");

        request.setEntity(new StringEntity(String.format("""
                { "password": "%s" }
                """, newPassword)));

        HttpResponse response = httpClient.execute(request);
        assertEquals(204, response.getStatusLine().getStatusCode(),
                "Expected 204 No Content");

        // Verify new password works
        HttpGet getRequest = new HttpGet(baseUrl + BASE_PATH + "/self");
        getRequest.setHeader("Authorization", getBasicAuthHeader(EMAIL, newPassword));

        HttpResponse getResponse = httpClient.execute(getRequest);
        assertEquals(200, getResponse.getStatusLine().getStatusCode(),
                "Should authenticate with new password");
    }

}