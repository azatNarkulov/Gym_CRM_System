Feature: Processing of workload messages
  The service receives messages about added and deleted trainings
  and keeps the monthly workload of every trainer up to date.

  @workload-message @positive
  Scenario: The first training creates the monthly workload
    When a message adds a training of "PT1H30M" on "2026-11-15" for trainer "john.trainer"
    Then the message is accepted
    And the workload of trainer "john.trainer" for year 2026 and month 11 is 1.5 hours

  @workload-message @positive
  Scenario: Several trainings in one month are summed up
    Given trainer "john.trainer" has already trained "PT1H" on "2026-11-03"
    When a message adds a training of "PT30M" on "2026-11-20" for trainer "john.trainer"
    Then the workload of trainer "john.trainer" for year 2026 and month 11 is 1.5 hours

  @workload-message @positive
  Scenario: Deleting a training reduces the monthly workload
    Given trainer "john.trainer" has already trained "PT2H" on "2026-11-03"
    When a message deletes a training of "PT30M" on "2026-11-20" for trainer "john.trainer"
    Then the workload of trainer "john.trainer" for year 2026 and month 11 is 1.5 hours

  @workload-message @edge
  Scenario: Deleting the whole recorded time leaves zero workload
    Given trainer "john.trainer" has already trained "PT1H" on "2026-11-03"
    When a message deletes a training of "PT1H" on "2026-11-03" for trainer "john.trainer"
    Then the message is accepted
    And the workload of trainer "john.trainer" for year 2026 and month 11 is 0 hours

  @workload-message @negative
  Scenario: Deleting more than was recorded is rejected and changes nothing
    Given trainer "john.trainer" has already trained "PT1H" on "2026-11-03"
    When a message deletes a training of "PT2H" on "2026-11-03" for trainer "john.trainer"
    Then the message is rejected as an invalid workload change
    And the workload of trainer "john.trainer" for year 2026 and month 11 is 1 hours

  @workload-message @negative
  Scenario: Deleting a training of a trainer without any workload is rejected
    When a message deletes a training of "PT1H" on "2026-11-03" for trainer "new.trainer"
    Then the message is rejected as an invalid workload change

  @workload-message @negative
  Scenario Outline: A message with invalid data is rejected
    When the broker delivers the message:
      """
      {"trainerUsername": "<username>", "trainerFirstName": "Test", "trainerLastName": "Trainer",
       "isActive": true, "trainingDate": "2026-11-15", "trainingDuration": "<duration>", "actionType": "ADD"}
      """
    Then the message is rejected as invalid message data

    Examples:
      | case                | username     | duration |
      | blank username      |              | PT1H     |
      | zero duration       | john.trainer | PT0S     |
      | negative duration   | john.trainer | -PT1H    |

  @workload-message @negative
  Scenario: A message that is not JSON is rejected
    When the broker delivers the message:
      """
      this is not json
      """
    Then the message is rejected as a malformed message

  @workload-message @negative
  Scenario: A message with an unknown action is rejected
    When the broker delivers the message:
      """
      {"trainerUsername": "john.trainer", "trainerFirstName": "Test", "trainerLastName": "Trainer",
       "isActive": true, "trainingDate": "2026-11-15", "trainingDuration": "PT1H", "actionType": "REMOVE"}
      """
    Then the message is rejected as a malformed message
