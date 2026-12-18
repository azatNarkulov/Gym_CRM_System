Feature: Authentication
  Users log in with the credentials issued at registration and receive a token for the other endpoints.

  @login @security @positive
  Scenario: A registered trainee logs in with the issued password
    Given a trainee "Login Success" is registered
    When "Login Success" logs in with the issued password
    Then the response status is 200
    And the response contains a token

  @login @security @negative
  Scenario: Login with unknown credentials is rejected
    When a user logs in with username "unknown.user" and password "wrong-password"
    Then the response status is 401

  @login @security @negative
  Scenario: Login with a wrong password is rejected
    Given a trainee "Wrong Password" is registered
    When "Wrong Password" logs in with password "not-the-password"
    Then the response status is 401

  @login @security @negative
  Scenario Outline: Login without a username or a password is rejected
    When a user logs in with username "<username>" and password "<password>"
    Then the response status is 400

    Examples:
      | username  | password |
      |           | secret   |
      | some.user |          |

  @login @security @edge
  Scenario: An account is blocked after repeated failed logins
    Given a trainee "Locked User" is registered
    When "Locked User" logs in with a wrong password 3 times
    And "Locked User" logs in with the issued password
    Then the response status is 429

  @change-password @security @positive
  Scenario: A user logs in with a new password after changing it
    Given a trainee "Password Change" is registered
    When "Password Change" changes the password to "NewPassw0rd"
    And "Password Change" logs in with password "NewPassw0rd"
    Then the response status is 200
    And the response contains a token

  @change-password @security @negative
  Scenario: Changing the password with a wrong old password is rejected
    Given a trainee "Password Wrong" is registered
    When "Password Wrong" changes the password from "not-the-password" to "NewPassw0rd"
    Then the response status is 401

  @logout @security @positive
  Scenario: A token stops working after logout
    Given a trainee "Logout User" is registered
    When "Logout User" logs out
    And "Logout User" requests the trainee profile of "Logout User"
    Then the response status is 401

  @logout @security @negative
  Scenario: Logout with an invalid token is rejected
    When a user logs out with the token "not-a-jwt"
    Then the response status is 401
