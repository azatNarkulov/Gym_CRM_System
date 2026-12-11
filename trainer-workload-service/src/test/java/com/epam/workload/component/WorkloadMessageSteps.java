package com.epam.workload.component;

import com.epam.workload.exception.InvalidWorkloadChangeException;
import com.epam.workload.messaging.TrainerWorkloadListener;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.validation.ConstraintViolationException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class WorkloadMessageSteps {

    private static final String MESSAGE_TEMPLATE = """
            {"trainerUsername": "%s", "trainerFirstName": "Test", "trainerLastName": "Trainer", "isActive": true,
             "trainingDate": "%s", "trainingDuration": "%s", "actionType": "%s"}""";

    private final TrainerWorkloadListener listener;
    private final WorkloadApi workloadApi;

    private RuntimeException rejection;

    public WorkloadMessageSteps(TrainerWorkloadListener listener, MockMvc mockMvc) {
        this.listener = listener;
        this.workloadApi = new WorkloadApi(mockMvc);
    }

    @Given("trainer {string} has already trained {string} on {string}")
    public void trainerHasAlreadyTrained(String username, String duration, String date) {
        deliverAsNewMessage(MESSAGE_TEMPLATE.formatted(username, date, duration, "ADD"));
    }

    @When("a message adds a training of {string} on {string} for trainer {string}")
    public void aMessageAddsATraining(String duration, String date, String username) {
        deliverAsNewMessage(MESSAGE_TEMPLATE.formatted(username, date, duration, "ADD"));
    }

    @When("a message deletes a training of {string} on {string} for trainer {string}")
    public void aMessageDeletesATraining(String duration, String date, String username) {
        deliverAsNewMessage(MESSAGE_TEMPLATE.formatted(username, date, duration, "DELETE"));
    }

    @When("the broker delivers the message:")
    public void theBrokerDeliversTheMessage(String json) {
        deliverAsNewMessage(json);
    }

    @Then("the message is accepted")
    public void theMessageIsAccepted() {
        assertThat(rejection).isNull();
    }

    @Then("the message is rejected as an invalid workload change")
    public void theMessageIsRejectedAsAnInvalidWorkloadChange() {
        assertThat(rejection).isInstanceOf(InvalidWorkloadChangeException.class);
    }

    @Then("the message is rejected as invalid message data")
    public void theMessageIsRejectedAsInvalidMessageData() {
        assertThat(rejection).isInstanceOf(ConstraintViolationException.class);
    }

    @Then("the message is rejected as a malformed message")
    public void theMessageIsRejectedAsAMalformedMessage() {
        assertThat(rejection).isInstanceOf(IllegalArgumentException.class);
    }

    @Then("the workload of trainer {string} for year {int} and month {int} is {double} hours")
    public void theWorkloadIs(String username, int year, int month, double expectedHours) throws Exception {
        String token = TestJwt.createToken("workload.reader");
        workloadApi.getWorkload(username, String.valueOf(year), String.valueOf(month), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.years[0].months[0].trainingSummaryDurationHours").value(expectedHours));
    }

    private void deliverAsNewMessage(String json) {
        deliver(json, "ID:" + UUID.randomUUID());
    }

    private void deliver(String json, String messageId) {
        rejection = null;
        try {
            listener.receive(json, messageId, null);
        } catch (RuntimeException exception) {
            rejection = exception;
        }
    }
}
