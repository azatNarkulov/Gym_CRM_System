package com.epam.integration;

import io.cucumber.java.en.Then;

import static org.assertj.core.api.Assertions.assertThat;

public class ResponseSteps {

    private final ScenarioContext scenarioContext;

    public ResponseSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
    }

    @Then("the response status is {int}")
    public void checkResponseStatus(int expectedStatus) {
        assertThat(scenarioContext.getLastResponse().status()).isEqualTo(expectedStatus);
    }
}
