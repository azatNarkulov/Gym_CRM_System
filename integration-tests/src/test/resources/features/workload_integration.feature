Feature: Trainer workload across both services
  The gym-crm-app reports every booked and deleted training to the trainer workload service through the queue.

  @integration @add-training @get-workload @positive
  Scenario: A booked training appears in the trainer workload
    Given a trainee "Ivan" is registered
    And a trainer "Petr" with specialization "YOGA" is registered
    When trainee "Ivan" books a training with trainer "Petr" on "2026-11-15" lasting "PT1H30M"
    Then the response status is 200
    And the workload of trainer "Petr" for year 2026 and month 11 becomes 1.5 hours

  @integration @delete-trainee @get-workload @positive
  Scenario: Deleting a trainee removes their trainings from the trainer workload
    Given a trainee "Ivan" is registered
    And a trainer "Petr" with specialization "YOGA" is registered
    And trainee "Ivan" has booked a training with trainer "Petr" on "2026-11-15" lasting "PT1H"
    And the workload of trainer "Petr" for year 2026 and month 11 becomes 1 hours
    When trainee "Ivan" deletes their profile
    Then the response status is 200
    And the workload of trainer "Petr" for year 2026 and month 11 becomes 0 hours

  @integration @add-training @negative
  Scenario: A rejected training does not reach the trainer workload
    Given a trainee "Ivan" is registered
    And a trainer "Petr" with specialization "YOGA" is registered
    When trainee "Ivan" books a training with trainer "Petr" on "2026-11-15" lasting "PT0S"
    Then the response status is 400
    And the workload service has no record of trainer "Petr" for year 2026 and month 11

  @integration @get-workload @security @negative
  Scenario: The workload service rejects a request without a token
    Given a trainer "Petr" with specialization "YOGA" is registered
    When the workload of trainer "Petr" for year 2026 and month 11 is requested without a token
    Then the response status is 401
