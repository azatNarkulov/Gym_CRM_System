package com.epam.component;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.HttpMethod;

import java.util.Map;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class ProfileSteps {

    private final ApiClient apiClient;
    private final ApiContext context;

    public ProfileSteps(ApiClient apiClient, ApiContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @When("{string} requests the trainee profile of {string}")
    public void requestsTheTraineeProfile(String requester, String owner) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET, "/api/trainees/" + context.usernameOf(owner), null,
                context.user(requester).token()));
    }

    @When("{string} requests the trainer profile of {string}")
    public void requestsTheTrainerProfile(String requester, String owner) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET, "/api/trainers/" + context.usernameOf(owner), null,
                context.user(requester).token()));
    }

    @When("an anonymous client requests the trainee profile of {string}")
    public void anAnonymousClientRequestsTheTraineeProfile(String owner) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET, "/api/trainees/" + context.usernameOf(owner), null, null));
    }

    @When("{string} updates their trainee profile with first name {string} and last name {string}")
    public void updatesTheirTraineeProfile(String owner, String firstName, String lastName) throws Exception {
        updateProfile("/api/trainees/", owner, firstName, lastName);
    }

    @When("{string} updates their trainer profile with first name {string} and last name {string}")
    public void updatesTheirTrainerProfile(String owner, String firstName, String lastName) throws Exception {
        updateProfile("/api/trainers/", owner, firstName, lastName);
    }

    @When("{string} deletes the trainee profile of {string}")
    public void deletesTheTraineeProfile(String requester, String owner) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.DELETE, "/api/trainees/" + context.usernameOf(owner), null,
                context.user(requester).token()));
    }

    @When("{string} sets the trainee status of {string} to {word}")
    public void setsTheTraineeStatus(String requester, String owner, String status) throws Exception {
        setStatus("/api/trainees/", requester, owner, status);
    }

    @When("{string} sets the trainer status of {string} to {word}")
    public void setsTheTrainerStatus(String requester, String owner, String status) throws Exception {
        setStatus("/api/trainers/", requester, owner, status);
    }

    @Then("the response shows first name {string}")
    public void theResponseShowsFirstName(String firstName) throws Exception {
        context.getResponse().andExpect(jsonPath("$.firstName").value(firstName));
    }

    @Then("the response shows the profile of {string}")
    public void theResponseShowsTheProfileOf(String owner) throws Exception {
        context.getResponse().andExpect(jsonPath("$.username").value(context.usernameOf(owner)));
    }

    private void updateProfile(String basePath, String owner, String firstName, String lastName) throws Exception {
        RegisteredUser user = context.user(owner);
        Map<String, Object> body = Map.of("firstName", firstName, "lastName", lastName, "isActive", true);
        context.setResponse(apiClient.send(HttpMethod.PUT, basePath + user.username(), body, user.token()));
    }

    private void setStatus(String basePath, String requester, String owner, String status) throws Exception {
        Map<String, Object> body = Map.of("isActive", "active".equals(status));
        context.setResponse(apiClient.send(HttpMethod.PATCH, basePath + context.usernameOf(owner) + "/activate", body,
                context.user(requester).token()));
    }
}
