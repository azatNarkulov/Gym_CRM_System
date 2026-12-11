Feature: Trainings
  A trainee books trainings with trainers and sees their own trainings.

  @add-training @positive
  Scenario: A trainee books a training
    Given a trainee "Book Trainee" is registered
    And a trainer "Book Coach" with specialization "YOGA" is registered
    When trainee "Book Trainee" books a "YOGA" training "Morning class" with trainer "Book Coach" on "2026-11-15" lasting "PT1H30M"
    Then the response status is 200

  @add-training @negative
  Scenario: A training with an unknown trainer is rejected
    Given a trainee "Unknown Trainee" is registered
    When trainee "Unknown Trainee" books a "YOGA" training "Ghost class" with trainer "unknown.trainer" on "2026-11-15" lasting "PT1H"
    Then the response status is 404

  @add-training @negative
  Scenario Outline: A training with an invalid duration is rejected
    Given a trainee "Invalid Trainee" is registered
    And a trainer "Invalid Coach" with specialization "YOGA" is registered
    When trainee "Invalid Trainee" books a "YOGA" training "Bad class" with trainer "Invalid Coach" on "2026-11-15" lasting "<duration>"
    Then the response status is 400

    Examples:
      | duration |
      | PT0S     |
      | -PT1H    |

  @add-training @negative @edge
  Scenario: A training with an unknown training type is rejected
    Given a trainee "Type Trainee" is registered
    And a trainer "Type Coach" with specialization "YOGA" is registered
    When trainee "Type Trainee" books a "PILATES" training "Unknown class" with trainer "Type Coach" on "2026-11-15" lasting "PT1H"
    Then the response status is 400
    And the response message is "Unknown training type: PILATES"

  @add-training @security @negative
  Scenario: A training request without a token is rejected
    When an anonymous client books a "YOGA" training "Secret class" with trainer "any.trainer" on "2026-11-15" lasting "PT1H"
    Then the response status is 401

  @trainee-trainings @positive
  Scenario: A booked training appears in the trainee trainings
    Given a trainee "List Trainee" is registered
    And a trainer "List Coach" with specialization "YOGA" is registered
    And trainee "List Trainee" has booked a "YOGA" training "Evening class" with trainer "List Coach" on "2026-11-16" lasting "PT1H"
    When "List Trainee" requests the trainings of trainee "List Trainee"
    Then the response status is 200
    And the response lists the training "Evening class"

  @trainee-trainings @security @negative
  Scenario: A trainee cannot see the trainings of another trainee
    Given a trainee "Peeking Trainee" is registered
    And a trainee "Private Trainee" is registered
    When "Peeking Trainee" requests the trainings of trainee "Private Trainee"
    Then the response status is 403
