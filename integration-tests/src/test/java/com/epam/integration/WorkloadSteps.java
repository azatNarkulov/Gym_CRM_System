package com.epam.integration;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

public class WorkloadSteps {

    private static final Duration MESSAGE_PROCESSING_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration MESSAGE_ABSENCE_WAIT = Duration.ofSeconds(3);

    private final HttpApi api;
    private final ScenarioContext scenarioContext;

    public WorkloadSteps(HttpApi api, ScenarioContext scenarioContext) {
        this.api = api;
        this.scenarioContext = scenarioContext;
    }

    @When("the workload of trainer {string} for year {int} and month {int} is requested without a token")
    public void requestWorkloadWithoutToken(String trainer, int year, int month) {
        scenarioContext.setLastResponse(requestWorkload(trainer, year, month, null));
    }

    @Then("the workload of trainer {string} for year {int} and month {int} becomes {double} hours")
    public void waitForWorkloadHours(String trainer, int year, int month, double expectedHours) {
        String token = scenarioContext.getUser(trainer).token();
        await().atMost(MESSAGE_PROCESSING_TIMEOUT).pollInterval(Duration.ofMillis(500)).untilAsserted(() -> {
            ApiResponse response = requestWorkload(trainer, year, month, token);
            assertThat(response.status()).isEqualTo(200);
            assertThat(response.body().at("/years/0/months/0/trainingSummaryDurationHours").asDouble())
                    .isEqualTo(expectedHours);
        });
    }

    @Then("the workload service has no record of trainer {string} for year {int} and month {int}")
    public void checkWorkloadNotRecorded(String trainer, int year, int month) {
        String token = scenarioContext.getUser(trainer).token();
        await().during(MESSAGE_ABSENCE_WAIT).atMost(MESSAGE_ABSENCE_WAIT.plusSeconds(2)).untilAsserted(() ->
                assertThat(requestWorkload(trainer, year, month, token).status()).isEqualTo(404));
    }

    private ApiResponse requestWorkload(String trainer, int year, int month, String bearerToken) {
        String path = "/api/trainers/%s/workload?year=%d&month=%d"
                .formatted(scenarioContext.getUser(trainer).username(), year, month);
        return api.callWorkload("GET", path, bearerToken);
    }
}
