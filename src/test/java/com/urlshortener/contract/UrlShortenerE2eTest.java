package com.urlshortener.contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.urlshortener.UrlShortenerApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(
    classes = UrlShortenerApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class UrlShortenerE2eTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void fullUrlLifecycle() {
        // 1. Create short URL
        String requestBody = "{\"url\": \"https://ejemplo.com/muy-larga\"}";
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, "application/json");
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> createResponse = rest.postForEntity("/shorten", request, String.class);
        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());

        // Extract shortCode from response
        String shortCode = createResponse.getBody()
                .replaceAll(".*\"shortCode\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        // 2. Verify URL info
        ResponseEntity<String> infoResponse = rest.getForEntity(
                "/api/urls/" + shortCode, String.class);
        assertEquals(HttpStatus.OK, infoResponse.getStatusCode());
        assertTrue(infoResponse.getBody().contains(shortCode));

        // 3. Redirect should return 302
        ResponseEntity<Void> redirectResponse = rest.exchange(
                "/" + shortCode,
                HttpMethod.GET,
                null,
                Void.class);
        assertEquals(HttpStatus.FOUND, redirectResponse.getStatusCode());

        // 4. Stats should show 1 click
        ResponseEntity<String> statsResponse = rest.getForEntity(
                "/api/urls/" + shortCode + "/stats", String.class);
        assertEquals(HttpStatus.OK, statsResponse.getStatusCode());
        assertTrue(statsResponse.getBody().contains("\"totalClicks\":1"));

        // 5. List all URLs
        ResponseEntity<String> listResponse = rest.getForEntity("/api/urls", String.class);
        assertEquals(HttpStatus.OK, listResponse.getStatusCode());
        assertTrue(listResponse.getBody().contains(shortCode));

        // 6. Update destination
        String updateBody = "{\"url\": \"https://ejemplo.com/nuevo-destino\"}";
        HttpEntity<String> updateRequest = new HttpEntity<>(updateBody, headers);
        ResponseEntity<String> updateResponse = rest.exchange(
                "/api/urls/" + shortCode,
                HttpMethod.PUT,
                updateRequest,
                String.class);
        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertTrue(updateResponse.getBody().contains("nuevo-destino"));

        // 7. Delete
        ResponseEntity<Void> deleteResponse = rest.exchange(
                "/api/urls/" + shortCode,
                HttpMethod.DELETE,
                null,
                Void.class);
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());

        // 8. Verify deleted
        ResponseEntity<String> afterDeleteResponse = rest.getForEntity(
                "/api/urls/" + shortCode, String.class);
        assertEquals(HttpStatus.NOT_FOUND, afterDeleteResponse.getStatusCode());
    }
}
