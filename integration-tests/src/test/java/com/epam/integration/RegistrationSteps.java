package com.epam.integration;

import io.cucumber.java.en.Given;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class RegistrationSteps {

    private final HttpApi api;
    private final ScenarioContext scenarioContext;

    public RegistrationSteps(HttpApi api, ScenarioContext scenarioContext) {
        this.api = api;
        this.scenarioContext = scenarioContext;
    }

    @Given("a trainee {string} is registered")
    public void registerTrainee(String alias) {
        registerUser(alias, "/api/trainees/register", Map.of(
                "firstName", alias, "lastName", scenarioContext.createUniqueLastName("Trainee")));
    }

    @Given("a trainer {string} with specialization {string} is registered")
    public void registerTrainer(String alias, String specialization) {
        registerUser(alias, "/api/trainers/register", Map.of(
                "firstName", alias, "lastName", scenarioContext.createUniqueLastName("Trainer"),
                "specialization", specialization));
    }

    private void registerUser(String alias, String path, Map<String, String> body) {
        ApiResponse response = api.callGymCrm("POST", path, body, null);
        assertThat(response.status()).isEqualTo(200);
        scenarioContext.saveUser(alias, new RegisteredUser(
                response.body().get("username").asText(), response.body().get("token").asText()));
    }
}
