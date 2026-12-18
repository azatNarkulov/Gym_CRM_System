package com.epam.integration;

import com.fasterxml.jackson.databind.JsonNode;

public record ApiResponse(int status, JsonNode body) {
}
