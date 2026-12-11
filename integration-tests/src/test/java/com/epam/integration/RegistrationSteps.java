package com.epam.integration;

import io.cucumber.java.en.Given;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class RegistrationSteps {

    private final HttpApi api;
    private final TestWorld world;

    public RegistrationSteps(HttpApi api, TestWorld world) {
        this.api = api;
        this.world = world;
    }

    @Given("a trainee {string} is registered")
    public void aTraineeIsRegistered(String alias) {
        register(alias, "/api/trainees/register", Map.of(
                "firstName", alias, "lastName", world.uniqueLastName("Trainee")));
    }

    @Given("a trainer {string} with specialization {string} is registered")
    public void aTrainerIsRegistered(String alias, String specialization) {
        register(alias, "/api/trainers/register", Map.of(
                "firstName", alias, "lastName", world.uniqueLastName("Trainer"), "specialization", specialization));
    }

    private void register(String alias, String path, Map<String, String> body) {
        ApiResponse response = api.callGymCrm("POST", path, body, null);
        assertThat(response.status()).isEqualTo(200);
        world.rememberUser(alias, new TestWorld.RegisteredUser(
                response.body().get("username").asText(), response.body().get("token").asText()));
    }
}
