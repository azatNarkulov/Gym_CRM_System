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
    public void aTraineeIsRegistered(String fullName) throws Exception {
        rememberRegistration(fullName, registerTrainee(fullName));
    }

    @Given("a trainer {string} with specialization {string} is registered")
    public void aTrainerIsRegistered(String fullName, String specialization) throws Exception {
        rememberRegistration(fullName, registerTrainer(fullName, specialization));
    }

    @When("a trainee registers as {string}")
    public void aTraineeRegistersAs(String fullName) throws Exception {
        context.setResponse(registerTrainee(fullName));
    }

    @When("a trainee registers with first name {string} and last name {string}")
    public void aTraineeRegistersWithNames(String firstName, String lastName) throws Exception {
        Map<String, Object> body = Map.of("firstName", firstName, "lastName", lastName);
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/trainees/register", body, null));
    }

    @When("a trainer registers as {string} with specialization {string}")
    public void aTrainerRegistersAs(String fullName, String specialization) throws Exception {
        context.setResponse(registerTrainer(fullName, specialization));
    }

    @When("a trainer registers as {string} without a specialization")
    public void aTrainerRegistersWithoutSpecialization(String fullName) throws Exception {
        Map<String, Object> body = new HashMap<>(namesOf(fullName));
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/trainers/register", body, null));
    }

    @Then("the response contains username {string}, a password and a token")
    public void theResponseContainsCredentials(String expectedUsername) throws Exception {
        context.getResponse()
                .andExpect(jsonPath("$.username").value(expectedUsername))
                .andExpect(jsonPath("$.password").value(not(emptyOrNullString())))
                .andExpect(jsonPath("$.token").value(not(emptyOrNullString())));
    }

    private ResultActions registerTrainee(String fullName) throws Exception {
        return apiClient.send(HttpMethod.POST, "/api/trainees/register", namesOf(fullName), null);
    }

    private ResultActions registerTrainer(String fullName, String specialization) throws Exception {
        Map<String, Object> body = new HashMap<>(namesOf(fullName));
        body.put("specialization", specialization);
        return apiClient.send(HttpMethod.POST, "/api/trainers/register", body, null);
    }

    private Map<String, Object> namesOf(String fullName) {
        String[] names = fullName.split(" ", 2);
        return Map.of("firstName", names[0], "lastName", names[1]);
    }

    private void rememberRegistration(String fullName, ResultActions registration) throws Exception {
        String content = registration.andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(content);
        context.rememberUser(fullName, new RegisteredUser(
                json.get("username").asText(), json.get("password").asText(), json.get("token").asText()));
    }
}
