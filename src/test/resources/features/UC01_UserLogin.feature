Feature: UC-01 User Login
  As a registered library user
  I want to log into my library account
  So that I can access the library services and features associated with my role

  Rule: R1.1 Valid credentials log the user in with their account's role

    Scenario: Borrower successfully logs in
      Given a new library system
      When "Samir" logs in with the password "sam.123"
      Then the current user should be "Samir"
      And the current user should have the role of a "Borrower"

    Scenario: Librarian successfully logs in
      Given a new library system
      When "Ruth" logs in with the password "keep!quiet"
      Then the current user should be "Ruth"
      And the current user should have the role of a "Librarian"

  Rule: R1.2 Invalid credentials are rejected, and no user is logged in

    Scenario: Registered borrower enters an incorrect password
      Given a new library system
      When "Samir" logs in with the password "wrong.123"
      Then do not allow the user to be logged in

    Scenario: Unknown username attempts to log in
      Given a new library system
      When "UnknownUser" logs in with the password "sam.123"
      Then do not allow the user to be logged in

  Rule: R1.3 A borrower who is first in the hold queue for a title with an Available copy is notified at login

    Scenario: First borrower receives notification for an available held title
      Given a new library system
      And "Samir" has borrowed "The Silent Patient"
      And "Ben" is first in the hold queue for "The Silent Patient"
      And "Samir" has returned "The Silent Patient"
      When "Ben" logs in with the password "booklover23"
      Then "Ben" should receive an available hold notification

    Scenario: Second borrower does not receive the first borrower's notification
      Given a new library system
      And "Samir" has borrowed "The Silent Patient"
      And "Ben" is first in the hold queue for "The Silent Patient"
      And "Tim" is second in the hold queue for "The Silent Patient"
      And "Samir" has returned "The Silent Patient"
      When "Tim" logs in with the password "i_liketoRead47"
      Then "Tim" should not receive an available hold notification