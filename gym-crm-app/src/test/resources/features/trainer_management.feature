Feature: Trainer profile management
  A trainer updates, activates and deactivates only their own profile and sees their own trainings.

  @update-trainer @positive
  Scenario: A trainer updates their profile
    Given a trainer "Update Coach" with specialization "YOGA" is registered
    When "Update Coach" updates their trainer profile with first name "Updated" and last name "Coach"
    Then the response status is 200
    And the response shows first name "Updated"

  @update-trainer @negative
  Scenario: A trainer profile without a first name is rejected
    Given a trainer "Blank Coach" with specialization "YOGA" is registered
    When "Blank Coach" updates their trainer profile with first name "" and last name "Coach"
    Then the response status is 400

  @activate-trainer @positive
  Scenario: A trainer deactivates their profile
    Given a trainer "Resting Coach" with specialization "YOGA" is registered
    When "Resting Coach" sets the trainer status of "Resting Coach" to inactive
    Then the response status is 200

  @activate-trainer @security @negative
  Scenario: A trainer cannot deactivate another trainer
    Given a trainer "Rival Coach" with specialization "YOGA" is registered
    And a trainer "Target Coach" with specialization "FITNESS" is registered
    When "Rival Coach" sets the trainer status of "Target Coach" to inactive
    Then the response status is 403

  @trainer-trainings @positive
  Scenario: A trainer sees their trainings
    Given a trainee "Pupil Trainee" is registered
    And a trainer "Busy Coach" with specialization "YOGA" is registered
    And trainee "Pupil Trainee" has booked a "YOGA" training "Group class" with trainer "Busy Coach" on "2026-11-16" lasting "PT1H"
    When "Busy Coach" requests the trainings of trainer "Busy Coach"
    Then the response status is 200
    And the response lists the training "Group class"

  @trainer-trainings @security @negative
  Scenario: A trainer cannot see the trainings of another trainer
    Given a trainer "Jealous Coach" with specialization "YOGA" is registered
    And a trainer "Popular Coach" with specialization "FITNESS" is registered
    When "Jealous Coach" requests the trainings of trainer "Popular Coach"
    Then the response status is 403
