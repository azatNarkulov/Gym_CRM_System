package com.epam.integration;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ScenarioContext {

    private final Map<String, RegisteredUser> usersByAlias = new HashMap<>();
    private ApiResponse lastResponse;

    public String createUniqueLastName(String lastName) {
        return lastName + UUID.randomUUID().toString().substring(0, 8);
    }

    public void saveUser(String alias, RegisteredUser user) {
        usersByAlias.put(alias, user);
    }

    public RegisteredUser getUser(String alias) {
        RegisteredUser user = usersByAlias.get(alias);
        if (user == null) {
            throw new IllegalStateException("User is not registered in this scenario: " + alias);
        }
        return user;
    }

    public ApiResponse getLastResponse() {
        return lastResponse;
    }

    public void setLastResponse(ApiResponse lastResponse) {
        this.lastResponse = lastResponse;
    }
}
