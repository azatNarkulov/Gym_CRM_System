package com.epam.workload.component;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class WorkloadMessageSteps {

    private static final String DEAD_LETTER_QUEUE = "ActiveMQ.DLQ";
    private static final Duration PROCESSING_TIMEOUT = Duration.ofSeconds(10);
    private static final double MINUTES_PER_HOUR = 60.0;
    private static final String MESSAGE_TEMPLATE = """
            {"trainerUsername": "%s", "trainerFirstName": "Test", "trainerLastName": "Trainer", "isActive": true,
             "trainingDate": "%s", "trainingDuration": "%s", "actionType": "%s"}""";

    private final JmsTemplate jmsTemplate;
    private final String workloadQueue;
    private final WorkloadApi workloadApi;

    private String sentMessage;

    public WorkloadMessageSteps(JmsTemplate jmsTemplate, @Value("${trainer.workload.queue}") String workloadQueue,
            MockMvc mockMvc) {
        this.jmsTemplate = jmsTemplate;
        this.workloadQueue = workloadQueue;
        this.workloadApi = new WorkloadApi(mockMvc);
    }

    @Given("trainer {string} has already trained {string} on {string}")
    public void recordPastTraining(String username, String duration, String date) {
        sendMessage(MESSAGE_TEMPLATE.formatted(username, date, duration, "ADD"));
        LocalDate trainingDate = LocalDate.parse(date);
        double durationHours = Duration.parse(duration).toMinutes() / MINUTES_PER_HOUR;
        waitForWorkloadHours(username, trainingDate.getYear(), trainingDate.getMonthValue(), durationHours);
    }

    @When("a message adds a training of {string} on {string} for trainer {string}")
    public void sendAddTrainingMessage(String duration, String date, String username) {
        sendMessage(MESSAGE_TEMPLATE.formatted(username, date, duration, "ADD"));
    }

    @When("a message deletes a training of {string} on {string} for trainer {string}")
    public void sendDeleteTrainingMessage(String duration, String date, String username) {
        sendMessage(MESSAGE_TEMPLATE.formatted(username, date, duration, "DELETE"));
    }

    @When("the message is sent to the workload queue:")
    public void sendMessage(String json) {
        sentMessage = json;
        jmsTemplate.convertAndSend(workloadQueue, json);
    }

    @Then("the message is moved to the dead letter queue")
    public void checkMessageMovedToDeadLetterQueue() {
        Object deadLetter = jmsTemplate.receiveAndConvert(DEAD_LETTER_QUEUE);
        assertThat(deadLetter).isEqualTo(sentMessage);
    }

    @Then("the workload of trainer {string} for year {int} and month {int} is {double} hours")
    public void waitForWorkloadHours(String username, int year, int month, double expectedHours) {
        String token = TestJwt.createToken("workload.reader");
        await().atMost(PROCESSING_TIMEOUT).untilAsserted(() ->
                workloadApi.getWorkload(username, String.valueOf(year), String.valueOf(month), token)
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.years[0].months[0].trainingSummaryDurationHours")
                                .value(expectedHours)));
    }
}
