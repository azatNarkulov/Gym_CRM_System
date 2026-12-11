package com.epam.workload.component;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class WorkloadAccessSteps {

    private static final String CLIENT_NAME = "workload.client";

    private final WorkloadApi workloadApi;

    private String bearerToken;
    private ResultActions response;

    public WorkloadAccessSteps(MockMvc mockMvc) {
        this.workloadApi = new WorkloadApi(mockMvc);
    }

    @Given("a client with a valid token")
    public void aClientWithAValidToken() {
        bearerToken = TestJwt.createToken(CLIENT_NAME);
    }

    @Given("a client with an invalid token")
    public void aClientWithAnInvalidToken() {
        bearerToken = "not-a-jwt";
    }

    @When("the client requests the workload of trainer {string} for year {int} and month {int}")
    public void theClientRequestsTheWorkload(String username, int year, int month) throws Exception {
        response = workloadApi.getWorkload(username, String.valueOf(year), String.valueOf(month), bearerToken);
    }

    @When("the client requests the workload of trainer {string} with year {string} and month {string}")
    public void theClientRequestsTheWorkloadWithRawPeriod(String username, String year, String month)
            throws Exception {
        response = workloadApi.getWorkload(username, year, month, bearerToken);
    }

    @When("the client requests the workload of trainer {string} without a period")
    public void theClientRequestsTheWorkloadWithoutPeriod(String username) throws Exception {
        response = workloadApi.getWorkload(username, null, null, bearerToken);
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expectedStatus) throws Exception {
        response.andExpect(status().is(expectedStatus));
    }

    @Then("the response message is {string}")
    public void theResponseMessageIs(String expectedMessage) throws Exception {
        response.andExpect(jsonPath("$.message").value(expectedMessage));
    }

    @Then("the response shows trainer {string} with {double} hours")
    public void theResponseShowsTrainerWithHours(String username, double expectedHours) throws Exception {
        response.andExpect(jsonPath("$.trainerUsername").value(username))
                .andExpect(jsonPath("$.years[0].months[0].trainingSummaryDurationHours").value(expectedHours));
    }
}
