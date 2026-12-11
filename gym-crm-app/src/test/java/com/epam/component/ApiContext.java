package com.epam.component;

import org.springframework.test.web.servlet.ResultActions;

import java.util.HashMap;
import java.util.Map;

public class ApiContext {

    private final Map<String, RegisteredUser> usersByFullName = new HashMap<>();
    private ResultActions response;

    public void rememberUser(String fullName, RegisteredUser user) {
        usersByFullName.put(fullName, user);
    }

    public RegisteredUser user(String fullName) {
        RegisteredUser user = usersByFullName.get(fullName);
        if (user == null) {
            throw new IllegalStateException("User is not registered in this scenario: " + fullName);
        }
        return user;
    }

    public String usernameOf(String fullNameOrUsername) {
        RegisteredUser user = usersByFullName.get(fullNameOrUsername);
        return user == null ? fullNameOrUsername : user.username();
    }

    public ResultActions getResponse() {
        return response;
    }

    public void setResponse(ResultActions response) {
        this.response = response;
    }
}
