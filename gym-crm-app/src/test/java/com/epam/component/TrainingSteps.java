package com.epam.component;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.HttpMethod;

import java.util.Map;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class TrainingSteps {

    private final ApiClient apiClient;
    private final ApiContext context;

    public TrainingSteps(ApiClient apiClient, ApiContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @Given("trainee {string} has booked a {string} training {string} with trainer {string} on {string} lasting {string}")
    public void traineeHasBookedATraining(String trainee, String type, String name, String trainer, String date,
            String duration) throws Exception {
        bookTraining(trainee, type, name, trainer, date, duration);
    }

    @When("trainee {string} books a {string} training {string} with trainer {string} on {string} lasting {string}")
    public void traineeBooksATraining(String trainee, String type, String name, String trainer, String date,
            String duration) throws Exception {
        bookTraining(trainee, type, name, trainer, date, duration);
    }

    @When("an anonymous client books a {string} training {string} with trainer {string} on {string} lasting {string}")
    public void anAnonymousClientBooksATraining(String type, String name, String trainer, String date,
            String duration) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/trainings",
                trainingBody("nobody", type, name, trainer, date, duration), null));
    }

    @When("{string} requests the trainings of trainee {string}")
    public void requestsTheTrainingsOfTrainee(String requester, String owner) throws Exception {
        requestTrainings("/api/trainees/", requester, owner);
    }

    @When("{string} requests the trainings of trainer {string}")
    public void requestsTheTrainingsOfTrainer(String requester, String owner) throws Exception {
        requestTrainings("/api/trainers/", requester, owner);
    }

    @Then("the response lists the training {string}")
    public void theResponseListsTheTraining(String trainingName) throws Exception {
        context.getResponse().andExpect(jsonPath("$[0].trainingName").value(trainingName));
    }

    private void bookTraining(String trainee, String type, String name, String trainer, String date,
            String duration) throws Exception {
        RegisteredUser user = context.user(trainee);
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/trainings",
                trainingBody(user.username(), type, name, context.usernameOf(trainer), date, duration),
                user.token()));
    }

    private Map<String, String> trainingBody(String traineeUsername, String type, String name,
            String trainerUsername, String date, String duration) {
        return Map.of("traineeUsername", traineeUsername, "trainerUsername", trainerUsername,
                "trainingName", name, "trainingDate", date, "trainingDuration", duration, "trainingType", type);
    }

    private void requestTrainings(String basePath, String requester, String owner) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.GET, basePath + context.usernameOf(owner) + "/trainings", null,
                context.user(requester).token()));
    }
}
