package com.epam.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class HttpApi {

    private static final String GYM_CRM_URL = System.getProperty("gym.crm.url", "http://localhost:18080");
    private static final String WORKLOAD_URL = System.getProperty("workload.url", "http://localhost:18081");

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ApiResponse callGymCrm(String method, String path, Object body, String bearerToken) {
        return send(method, GYM_CRM_URL + path, body, bearerToken);
    }

    public ApiResponse callWorkload(String method, String path, String bearerToken) {
        return send(method, WORKLOAD_URL + path, null, bearerToken);
    }

    private ApiResponse send(String method, String url, Object body, String bearerToken) {
        try {
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url));
            if (body == null) {
                request.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                request.header("Content-Type", "application/json");
                request.method(method, HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)));
            }
            if (bearerToken != null) {
                request.header("Authorization", "Bearer " + bearerToken);
            }
            HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
            JsonNode json = response.body().isBlank() ? null : objectMapper.readTree(response.body());
            return new ApiResponse(response.statusCode(), json);
        } catch (IOException exception) {
            throw new IllegalStateException("Request failed: " + method + " " + url, exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request interrupted: " + method + " " + url, exception);
        }
    }
}
