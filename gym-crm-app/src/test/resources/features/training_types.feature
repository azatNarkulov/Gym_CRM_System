Feature: Training types
  Authenticated users read the list of available training types.

  @training-types @positive
  Scenario: A user reads all training types
    Given a trainee "Types Trainee" is registered
    When "Types Trainee" requests the training types
    Then the response status is 200
    And the response lists 5 training types

  @training-types @security @negative
  Scenario: Training types cannot be read without a token
    When an anonymous client requests the training types
    Then the response status is 401
