package com.epam.integration;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class TrainingSteps {

    private final HttpApi api;
    private final TestWorld world;

    public TrainingSteps(HttpApi api, TestWorld world) {
        this.api = api;
        this.world = world;
    }

    @Given("trainee {string} has booked a training with trainer {string} on {string} lasting {string}")
    public void traineeHasBookedATraining(String trainee, String trainer, String date, String duration) {
        ApiResponse response = bookTraining(trainee, trainer, date, duration);
        assertThat(response.status()).isEqualTo(200);
    }

    @When("trainee {string} books a training with trainer {string} on {string} lasting {string}")
    public void traineeBooksATraining(String trainee, String trainer, String date, String duration) {
        world.setLastResponse(bookTraining(trainee, trainer, date, duration));
    }

    @When("trainee {string} deletes their profile")
    public void traineeDeletesTheirProfile(String trainee) {
        TestWorld.RegisteredUser user = world.user(trainee);
        world.setLastResponse(api.callGymCrm("DELETE", "/api/trainees/" + user.username(), null, user.token()));
    }

    private ApiResponse bookTraining(String trainee, String trainer, String date, String duration) {
        TestWorld.RegisteredUser traineeUser = world.user(trainee);
        Map<String, String> body = Map.of(
                "traineeUsername", traineeUser.username(),
                "trainerUsername", world.user(trainer).username(),
                "trainingName", "Integration training",
                "trainingDate", date,
                "trainingDuration", duration,
                "trainingType", "YOGA");
        return api.callGymCrm("POST", "/api/trainings", body, traineeUser.token());
    }
}
