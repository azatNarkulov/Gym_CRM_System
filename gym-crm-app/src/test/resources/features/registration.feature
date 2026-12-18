Feature: Registration
  New trainees and trainers register without a token and receive a username, a password and a token.

  @register-trainee @positive
  Scenario: A trainee registers
    When a trainee registers as "Mike Trainee"
    Then the response status is 200
    And the response contains username "Mike.Trainee", a password and a token

  @register-trainee @negative
  Scenario Outline: A trainee without a first or last name is rejected
    When a trainee registers with first name "<firstName>" and last name "<lastName>"
    Then the response status is 400

    Examples:
      | firstName | lastName |
      |           | Smith    |
      | John      |          |

  @register-trainer @positive
  Scenario: A trainer registers with a specialization
    When a trainer registers as "Anna Trainer" with specialization "YOGA"
    Then the response status is 200
    And the response contains username "Anna.Trainer", a password and a token

  @register-trainer @negative
  Scenario: A trainer without a specialization is rejected
    When a trainer registers as "No Specialization" without a specialization
    Then the response status is 400

  @register-trainer @negative @edge
  Scenario: A trainer with an unknown specialization is rejected
    When a trainer registers as "Wrong Specialization" with specialization "Yoga"
    Then the response status is 400
    And the response message is "Unknown training type: Yoga"
