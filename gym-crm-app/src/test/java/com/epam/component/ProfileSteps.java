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
    public void requestTraineeProfile(String requester, String owner) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET, "/api/trainees/" + context.resolveUsername(owner), null,
                context.getUser(requester).token()));
    }

    @When("{string} requests the trainer profile of {string}")
    public void requestTrainerProfile(String requester, String owner) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET, "/api/trainers/" + context.resolveUsername(owner), null,
                context.getUser(requester).token()));
    }

    @When("an anonymous client requests the trainee profile of {string}")
    public void requestTraineeProfileWithoutToken(String owner) throws Exception {
        context.setResponse(
                apiClient.send(HttpMethod.GET, "/api/trainees/" + context.resolveUsername(owner), null, null));
    }

    @When("{string} updates their trainee profile with first name {string} and last name {string}")
    public void updateTraineeProfile(String owner, String firstName, String lastName) throws Exception {
        sendProfileUpdateRequest("/api/trainees/", owner, firstName, lastName);
    }

    @When("{string} updates their trainer profile with first name {string} and last name {string}")
    public void updateTrainerProfile(String owner, String firstName, String lastName) throws Exception {
        sendProfileUpdateRequest("/api/trainers/", owner, firstName, lastName);
    }

    @When("{string} deletes the trainee profile of {string}")
    public void deleteTraineeProfile(String requester, String owner) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.DELETE, "/api/trainees/" + context.resolveUsername(owner), null,
                context.getUser(requester).token()));
    }

    @When("{string} sets the trainee status of {string} to {word}")
    public void setTraineeStatus(String requester, String owner, String status) throws Exception {
        sendStatusChangeRequest("/api/trainees/", requester, owner, status);
    }

    @When("{string} sets the trainer status of {string} to {word}")
    public void setTrainerStatus(String requester, String owner, String status) throws Exception {
        sendStatusChangeRequest("/api/trainers/", requester, owner, status);
    }

    @Then("the response shows first name {string}")
    public void checkResponseFirstName(String firstName) throws Exception {
        context.getResponse().andExpect(jsonPath("$.firstName").value(firstName));
    }

    @Then("the response shows the profile of {string}")
    public void checkResponseProfileOwner(String owner) throws Exception {
        context.getResponse().andExpect(jsonPath("$.username").value(context.resolveUsername(owner)));
    }

    private void sendProfileUpdateRequest(String basePath, String owner, String firstName, String lastName)
            throws Exception {
        RegisteredUser user = context.getUser(owner);
        Map<String, Object> body = Map.of("firstName", firstName, "lastName", lastName, "isActive", true);
        context.setResponse(apiClient.send(HttpMethod.PUT, basePath + user.username(), body, user.token()));
    }

    private void sendStatusChangeRequest(String basePath, String requester, String owner, String status)
            throws Exception {
        Map<String, Object> body = Map.of("isActive", "active".equals(status));
        context.setResponse(apiClient.send(HttpMethod.PATCH,
                basePath + context.resolveUsername(owner) + "/activate", body,
                context.getUser(requester).token()));
    }
}
