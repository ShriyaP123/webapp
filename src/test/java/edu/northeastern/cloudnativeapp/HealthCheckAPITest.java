package edu.northeastern.cloudnativeapp;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.*;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)

class HealthCheckAPITest {

    @LocalServerPort
    private int port;

    private String baseUrl;
    private CloseableHttpClient httpClient;


    @BeforeAll
    void setup() {
        baseUrl = "http://localhost:" + port;
        httpClient = HttpClients.createDefault();
    }

    @AfterAll
    void tearDown() throws IOException {
        if (httpClient != null) {
            httpClient.close();
        }
    }

    @Test
    void testHealthCheckGet() throws IOException {
        HttpGet request = new HttpGet(baseUrl + "/healthz");
        HttpResponse response = httpClient.execute(request);
        assertEquals(200, response.getStatusLine().getStatusCode());
    }

    @Test
    void testHealthCheckPostNotAllowed() throws IOException {
        HttpPost request = new HttpPost(baseUrl + "/healthz");
        HttpResponse response = httpClient.execute(request);
        assertEquals(405, response.getStatusLine().getStatusCode());
    }

    @Test
    void testHealthCheckPutNotAllowed() throws IOException {
        HttpPut request = new HttpPut(baseUrl + "/healthz");
        HttpResponse response = httpClient.execute(request);
        assertEquals(405, response.getStatusLine().getStatusCode());
    }

    @Test
    void testHealthCheckPatchNotAllowed() throws IOException {
        HttpPatch request = new HttpPatch(baseUrl + "/healthz");
        HttpResponse response = httpClient.execute(request);
        assertEquals(405, response.getStatusLine().getStatusCode());
    }

    @Test
    void testHealthCheckDeleteNotAllowed() throws IOException {
        HttpDelete request = new HttpDelete(baseUrl + "/healthz");
        HttpResponse response = httpClient.execute(request);
        assertEquals(405, response.getStatusLine().getStatusCode());
    }
}