Feature: Access to the trainer workload
  Clients read the monthly workload of a trainer over REST. Every request must carry a valid token.

  @get-workload @security @negative
  Scenario: A request with an invalid token is rejected
    Given a client with an invalid token
    When the client requests the workload of trainer "john.trainer" for year 2026 and month 11
    Then the response status is 401

  @get-workload @security @negative
  Scenario: A request without a token is rejected
    When the client requests the workload of trainer "john.trainer" for year 2026 and month 11
    Then the response status is 401

  @get-workload @positive
  Scenario: A client reads the workload recorded from messages
    Given trainer "john.trainer" has already trained "PT2H45M" on "2026-11-03"
    And a client with a valid token
    When the client requests the workload of trainer "john.trainer" for year 2026 and month 11
    Then the response status is 200
    And the response shows trainer "john.trainer" with 2.75 hours

  @get-workload @edge
  Scenario: A month without trainings has zero hours
    Given trainer "john.trainer" has already trained "PT2H" on "2026-10-03"
    And a client with a valid token
    When the client requests the workload of trainer "john.trainer" for year 2026 and month 11
    Then the response status is 200
    And the response shows trainer "john.trainer" with 0 hours

  @get-workload @negative
  Scenario: The workload of an unknown trainer is not found
    Given a client with a valid token
    When the client requests the workload of trainer "unknown.trainer" for year 2026 and month 11
    Then the response status is 404
    And the response message is "Trainer workload not found"

  @get-workload @negative
  Scenario Outline: A request with an invalid period is rejected
    Given a client with a valid token
    When the client requests the workload of trainer "john.trainer" with year "<year>" and month "<month>"
    Then the response status is 400

    Examples:
      | case                  | year  | month |
      | month is zero         | 2026  | 0     |
      | month is too big      | 2026  | 13    |
      | year is zero          | 0     | 11    |
      | year is too big       | 10000 | 11    |
      | month is not a number | 2026  | abc   |

  @get-workload @negative
  Scenario: A request without a period is rejected
    Given a client with a valid token
    When the client requests the workload of trainer "john.trainer" without a period
    Then the response status is 400
    And the response message is "Invalid request"
