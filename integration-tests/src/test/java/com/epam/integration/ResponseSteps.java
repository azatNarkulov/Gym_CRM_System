package com.epam.integration;

import io.cucumber.java.en.Then;

import static org.assertj.core.api.Assertions.assertThat;

public class ResponseSteps {

    private final TestWorld world;

    public ResponseSteps(TestWorld world) {
        this.world = world;
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expectedStatus) {
        assertThat(world.getLastResponse().status()).isEqualTo(expectedStatus);
    }
}
