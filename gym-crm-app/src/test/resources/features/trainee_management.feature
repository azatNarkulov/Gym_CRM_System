Feature: Trainee profile management
  A trainee updates, activates, deactivates and deletes only their own profile and chooses their trainers.

  @update-trainee @positive
  Scenario: A trainee updates their profile
    Given a trainee "Update Trainee" is registered
    When "Update Trainee" updates their trainee profile with first name "Updated" and last name "Trainee"
    Then the response status is 200
    And the response shows first name "Updated"

  @update-trainee @negative
  Scenario: A trainee profile without a first name is rejected
    Given a trainee "Blank Trainee" is registered
    When "Blank Trainee" updates their trainee profile with first name "" and last name "Trainee"
    Then the response status is 400

  @delete-trainee @positive
  Scenario: A trainee deletes their profile
    Given a trainee "Leaving Trainee" is registered
    When "Leaving Trainee" deletes the trainee profile of "Leaving Trainee"
    Then the response status is 200
    And "Leaving Trainee" can no longer log in

  @delete-trainee @security @negative
  Scenario: A trainee cannot delete the profile of another trainee
    Given a trainee "Angry Trainee" is registered
    And a trainee "Victim Trainee" is registered
    When "Angry Trainee" deletes the trainee profile of "Victim Trainee"
    Then the response status is 403

  @activate-trainee @positive
  Scenario: A trainee deactivates their profile
    Given a trainee "Resting Trainee" is registered
    When "Resting Trainee" sets the trainee status of "Resting Trainee" to inactive
    Then the response status is 200

  @activate-trainee @negative @edge
  Scenario: Activating an already active trainee is rejected
    Given a trainee "Active Trainee" is registered
    When "Active Trainee" sets the trainee status of "Active Trainee" to active
    Then the response status is 400

  @not-assigned-trainers @positive
  Scenario: A trainee sees the trainers not assigned to them
    Given a trainee "Choosing Trainee" is registered
    And a trainer "Free Coach" with specialization "YOGA" is registered
    When "Choosing Trainee" requests the trainers not assigned to "Choosing Trainee"
    Then the response status is 200
    And the response lists trainer "Free Coach"

  @not-assigned-trainers @security @negative
  Scenario: A trainee cannot see the trainers of another trainee
    Given a trainee "Nosy Trainee" is registered
    And a trainee "Other Trainee" is registered
    When "Nosy Trainee" requests the trainers not assigned to "Other Trainee"
    Then the response status is 403

  @update-trainee-trainers @positive
  Scenario: A trainee assigns a trainer
    Given a trainee "Assigning Trainee" is registered
    And a trainer "Chosen Coach" with specialization "YOGA" is registered
    When trainee "Assigning Trainee" assigns the trainer "Chosen Coach"
    Then the response status is 200
    And the response lists trainer "Chosen Coach"

  @update-trainee-trainers @negative
  Scenario: Assigning an unknown trainer is rejected
    Given a trainee "Hopeful Trainee" is registered
    When trainee "Hopeful Trainee" assigns the trainer "unknown.trainer"
    Then the response status is 404
