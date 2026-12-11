package com.epam.component;

import io.cucumber.java.en.Then;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CommonSteps {

    private final ApiContext context;

    public CommonSteps(ApiContext context) {
        this.context = context;
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expectedStatus) throws Exception {
        context.getResponse().andExpect(status().is(expectedStatus));
    }

    @Then("the response message is {string}")
    public void theResponseMessageIs(String expectedMessage) throws Exception {
        context.getResponse().andExpect(jsonPath("$.message").value(expectedMessage));
    }
}
