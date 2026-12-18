Feature: Access to profiles
  A user can read only their own profile, and only with a valid token.

  @get-trainee @security @negative
  Scenario: A request without a token is rejected
    Given a trainee "Profile Owner" is registered
    When an anonymous client requests the trainee profile of "Profile Owner"
    Then the response status is 401

  @get-trainee @security @positive
  Scenario: A trainee reads their own profile
    Given a trainee "Profile Owner" is registered
    When "Profile Owner" requests the trainee profile of "Profile Owner"
    Then the response status is 200
    And the response shows the profile of "Profile Owner"

  @get-trainee @security @negative
  Scenario: A trainee cannot read the profile of another trainee
    Given a trainee "First Trainee" is registered
    And a trainee "Second Trainee" is registered
    When "First Trainee" requests the trainee profile of "Second Trainee"
    Then the response status is 403
    And the response message is "Access denied"

  @get-trainer @security @positive
  Scenario: A trainer reads their own profile
    Given a trainer "Profile Coach" with specialization "FITNESS" is registered
    When "Profile Coach" requests the trainer profile of "Profile Coach"
    Then the response status is 200
    And the response shows the profile of "Profile Coach"

  @get-trainer @security @negative
  Scenario: A trainee cannot read the profile of a trainer
    Given a trainee "Curious Trainee" is registered
    And a trainer "Private Coach" with specialization "ZUMBA" is registered
    When "Curious Trainee" requests the trainer profile of "Private Coach"
    Then the response status is 403

  @get-trainer @security @negative
  Scenario: A trainer cannot read the profile of another trainer
    Given a trainer "First Coach" with specialization "YOGA" is registered
    And a trainer "Second Coach" with specialization "FITNESS" is registered
    When "First Coach" requests the trainer profile of "Second Coach"
    Then the response status is 403
