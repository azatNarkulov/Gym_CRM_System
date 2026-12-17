package com.epam.integration;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class TrainingSteps {

    private final HttpApi api;
    private final ScenarioContext scenarioContext;

    public TrainingSteps(HttpApi api, ScenarioContext scenarioContext) {
        this.api = api;
        this.scenarioContext = scenarioContext;
    }

    @Given("trainee {string} has booked a training with trainer {string} on {string} lasting {string}")
    public void prepareBookedTraining(String trainee, String trainer, String date, String duration) {
        ApiResponse response = sendTrainingBookingRequest(trainee, trainer, date, duration);
        assertThat(response.status()).isEqualTo(200);
    }

    @When("trainee {string} books a training with trainer {string} on {string} lasting {string}")
    public void bookTraining(String trainee, String trainer, String date, String duration) {
        scenarioContext.setLastResponse(sendTrainingBookingRequest(trainee, trainer, date, duration));
    }

    @When("trainee {string} deletes their profile")
    public void deleteTraineeProfile(String trainee) {
        RegisteredUser user = scenarioContext.getUser(trainee);
        scenarioContext.setLastResponse(
                api.callGymCrm("DELETE", "/api/trainees/" + user.username(), null, user.token()));
    }

    private ApiResponse sendTrainingBookingRequest(String trainee, String trainer, String date, String duration) {
        RegisteredUser traineeUser = scenarioContext.getUser(trainee);
        Map<String, String> body = Map.of(
                "traineeUsername", traineeUser.username(),
                "trainerUsername", scenarioContext.getUser(trainer).username(),
                "trainingName", "Integration training",
                "trainingDate", date,
                "trainingDuration", duration,
                "trainingType", "YOGA");
        return api.callGymCrm("POST", "/api/trainings", body, traineeUser.token());
    }
}
