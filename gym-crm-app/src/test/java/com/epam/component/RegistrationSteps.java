package com.epam.component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class RegistrationSteps {

    private final ApiClient apiClient;
    private final ApiContext context;
    private final ObjectMapper objectMapper;

    public RegistrationSteps(ApiClient apiClient, ApiContext context, ObjectMapper objectMapper) {
        this.apiClient = apiClient;
        this.context = context;
        this.objectMapper = objectMapper;
    }

    @Given("a trainee {string} is registered")
    public void registerTrainee(String fullName) throws Exception {
        saveRegisteredUser(fullName, sendTraineeRegistrationRequest(fullName));
    }

    @Given("a trainer {string} with specialization {string} is registered")
    public void registerTrainer(String fullName, String specialization) throws Exception {
        saveRegisteredUser(fullName, sendTrainerRegistrationRequest(fullName, specialization));
    }

    @When("a trainee registers as {string}")
    public void requestTraineeRegistration(String fullName) throws Exception {
        context.setResponse(sendTraineeRegistrationRequest(fullName));
    }

    @When("a trainee registers with first name {string} and last name {string}")
    public void requestTraineeRegistrationWithNames(String firstName, String lastName) throws Exception {
        Map<String, Object> body = Map.of("firstName", firstName, "lastName", lastName);
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/trainees/register", body, null));
    }

    @When("a trainer registers as {string} with specialization {string}")
    public void requestTrainerRegistration(String fullName, String specialization) throws Exception {
        context.setResponse(sendTrainerRegistrationRequest(fullName, specialization));
    }

    @When("a trainer registers as {string} without a specialization")
    public void requestTrainerRegistrationWithoutSpecialization(String fullName) throws Exception {
        Map<String, Object> body = new HashMap<>(splitFullName(fullName));
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/trainers/register", body, null));
    }

    @Then("the response contains username {string}, a password and a token")
    public void checkResponseContainsCredentials(String expectedUsername) throws Exception {
        context.getResponse()
                .andExpect(jsonPath("$.username").value(expectedUsername))
                .andExpect(jsonPath("$.password").value(not(emptyOrNullString())))
                .andExpect(jsonPath("$.token").value(not(emptyOrNullString())));
    }

    private ResultActions sendTraineeRegistrationRequest(String fullName) throws Exception {
        return apiClient.send(HttpMethod.POST, "/api/trainees/register", splitFullName(fullName), null);
    }

    private ResultActions sendTrainerRegistrationRequest(String fullName, String specialization) throws Exception {
        Map<String, Object> body = new HashMap<>(splitFullName(fullName));
        body.put("specialization", specialization);
        return apiClient.send(HttpMethod.POST, "/api/trainers/register", body, null);
    }

    private Map<String, Object> splitFullName(String fullName) {
        String[] names = fullName.split(" ", 2);
        return Map.of("firstName", names[0], "lastName", names[1]);
    }

    private void saveRegisteredUser(String fullName, ResultActions registration) throws Exception {
        String content = registration.andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(content);
        context.saveUser(fullName, new RegisteredUser(
                json.get("username").asText(), json.get("password").asText(), json.get("token").asText()));
    }
}
