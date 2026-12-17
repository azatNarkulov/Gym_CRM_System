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
    public void logIn(String username, String password) throws Exception {
        sendLoginRequest(username, password);
    }

    @When("{string} logs in with the issued password")
    public void logInWithIssuedPassword(String fullName) throws Exception {
        RegisteredUser user = context.getUser(fullName);
        sendLoginRequest(user.username(), user.password());
    }

    @When("{string} logs in with password {string}")
    public void logInWithPassword(String fullName, String password) throws Exception {
        sendLoginRequest(context.resolveUsername(fullName), password);
    }

    @When("{string} logs in with a wrong password {int} times")
    public void logInWithWrongPassword(String fullName, int attempts) throws Exception {
        for (int attempt = 0; attempt < attempts; attempt++) {
            sendLoginRequest(context.resolveUsername(fullName), "wrong-password");
        }
    }

    @When("{string} logs out")
    public void logOut(String fullName) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/logout", null, context.getUser(fullName).token()));
    }

    @When("a user logs out with the token {string}")
    public void logOutWithToken(String token) throws Exception {
        context.setResponse(apiClient.send(HttpMethod.POST, "/api/logout", null, token));
    }

    @When("{string} changes the password to {string}")
    public void changeIssuedPassword(String fullName, String newPassword) throws Exception {
        sendChangePasswordRequest(fullName, context.getUser(fullName).password(), newPassword);
    }

    @When("{string} changes the password from {string} to {string}")
    public void changePasswordWithOldPassword(String fullName, String oldPassword, String newPassword)
            throws Exception {
        sendChangePasswordRequest(fullName, oldPassword, newPassword);
    }

    @Then("{string} can no longer log in")
    public void checkLoginRejected(String fullName) throws Exception {
        logInWithIssuedPassword(fullName);
        context.getResponse().andExpect(status().isUnauthorized());
    }

    @Then("the response contains a token")
    public void checkResponseContainsToken() throws Exception {
        context.getResponse().andExpect(jsonPath("$.token").value(not(emptyOrNullString())));
    }

    private void sendLoginRequest(String username, String password) throws Exception {
        Map<String, String> body = Map.of("username", username, "password", password);
        context.setResponse(apiClient.send(HttpMethod.POST, LOGIN_PATH, body, null));
    }

    private void sendChangePasswordRequest(String fullName, String oldPassword, String newPassword) throws Exception {
        Map<String, String> body = Map.of("oldPassword", oldPassword, "newPassword", newPassword);
        context.setResponse(apiClient.send(HttpMethod.PUT, LOGIN_PATH, body, context.getUser(fullName).token()));
    }
}
