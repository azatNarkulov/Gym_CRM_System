package com.epam.component;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.HttpMethod;

import java.util.Map;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class AuthenticationSteps {

    private static final String LOGIN_PATH = "/api/login";

    private final ApiClient apiClient;
    private final ApiContext context;

    public AuthenticationSteps(ApiClient apiClient, ApiContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @When("a user logs in with username {string} and password {string}")
    public void aUserLogsIn(String username, String password) throws Exception {
        login(username, password);
    }

    @When("{string} logs in with the issued password")
    public void logsInWithTheIssuedPassword(String fullName) throws Exception {
        RegisteredUser user = context.user(fullName);
        login(user.username(), user.password());
    }

    @When("{string} logs in with password {string}")
    public void logsInWithPassword(String fullName, String password) throws Exception {
        login(context.usernameOf(fullName), password);
    }

    @When("{string} logs in with a wrong password {int} times")
    public void logsInWithAWrongPassword(String fullName, int attempts) throws Exception {
        for (int attempt = 0; attempt < attempts; attempt++) {
            login(context.usernameOf(fullName), "wrong-password");
        }
    }

    @When("{string} logs out")
    public void logsOut(String fullName) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/logout", null, context.user(fullName).token()));
    }

    @When("a user logs out with the token {string}")
    public void aUserLogsOutWithTheToken(String token) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/logout", null, token));
    }

    @When("{string} changes the password to {string}")
    public void changesThePasswordTo(String fullName, String newPassword) throws Exception {
        changePassword(fullName, context.user(fullName).password(), newPassword);
    }

    @When("{string} changes the password from {string} to {string}")
    public void changesThePasswordFrom(String fullName, String oldPassword, String newPassword) throws Exception {
        changePassword(fullName, oldPassword, newPassword);
    }

    @Then("{string} can no longer log in")
    public void canNoLongerLogIn(String fullName) throws Exception {
        logsInWithTheIssuedPassword(fullName);
        context.getResponse().andExpect(status().isUnauthorized());
    }

    @Then("the response contains a token")
    public void theResponseContainsAToken() throws Exception {
        context.getResponse().andExpect(jsonPath("$.token").value(not(emptyOrNullString())));
    }

    private void login(String username, String password) throws Exception {
        Map<String, String> body = Map.of("username", username, "password", password);
        context.setResponse(apiClient.send(HttpMethod.POST, LOGIN_PATH, body, null));
    }

    private void changePassword(String fullName, String oldPassword, String newPassword) throws Exception {
        Map<String, String> body = Map.of("oldPassword", oldPassword, "newPassword", newPassword);
        context.setResponse(apiClient.send(HttpMethod.PUT, LOGIN_PATH, body, context.user(fullName).token()));
    }
}
