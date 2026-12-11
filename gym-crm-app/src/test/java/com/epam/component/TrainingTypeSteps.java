package com.epam.component;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.HttpMethod;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class TrainingTypeSteps {

    private static final String TRAINING_TYPES_PATH = "/api/training-types";

    private final ApiClient apiClient;
    private final ApiContext context;

    public TrainingTypeSteps(ApiClient apiClient, ApiContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @When("{string} requests the training types")
    public void requestsTheTrainingTypes(String requester) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET, TRAINING_TYPES_PATH, null, context.user(requester).token()));
    }

    @When("an anonymous client requests the training types")
    public void anAnonymousClientRequestsTheTrainingTypes() throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET, TRAINING_TYPES_PATH, null, null));
    }

    @Then("the response lists {int} training types")
    public void theResponseListsTrainingTypes(int count) throws Exception {
        context.getResponse().andExpect(jsonPath("$.length()").value(count));
    }
}
