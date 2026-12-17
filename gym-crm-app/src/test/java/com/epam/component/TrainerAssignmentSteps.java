package com.epam.component;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.HttpMethod;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class TrainerAssignmentSteps {

    private final ApiClient apiClient;
    private final ApiContext context;

    public TrainerAssignmentSteps(ApiClient apiClient, ApiContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @When("{string} requests the trainers not assigned to {string}")
    public void requestNotAssignedTrainers(String requester, String trainee) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET,
                "/api/trainees/" + context.resolveUsername(trainee) + "/trainers/not-assigned", null,
                context.getUser(requester).token()));
    }

    @When("trainee {string} assigns the trainer {string}")
    public void assignTrainer(String trainee, String trainer) throws Exception {
        RegisteredUser user = context.getUser(trainee);
        Map<String, Object> body = Map.of("trainers",
                List.of(Map.of("trainerUsername", context.resolveUsername(trainer))));
        context.setResponse(apiClient.send(HttpMethod.PUT, "/api/trainees/" + user.username() + "/trainers", body,
                user.token()));
    }

    @Then("the response lists trainer {string}")
    public void checkResponseListsTrainer(String trainer) throws Exception {
        context.getResponse().andExpect(jsonPath("$[*].username", hasItem(context.resolveUsername(trainer))));
    }
}
