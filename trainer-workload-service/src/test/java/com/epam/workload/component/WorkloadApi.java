package com.epam.workload.component;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

final class WorkloadApi {

    private final MockMvc mockMvc;

    WorkloadApi(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    ResultActions getWorkload(String username, String year, String month, String bearerToken) throws Exception {
        MockHttpServletRequestBuilder request = get("/api/trainers/{username}/workload", username);
        if (year != null) {
            request.param("year", year);
        }
        if (month != null) {
            request.param("month", month);
        }
        if (bearerToken != null) {
            request.header("Authorization", "Bearer " + bearerToken);
        }
        return mockMvc.perform(request);
    }
}
