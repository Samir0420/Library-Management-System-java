Feature: UC-03 Return Book
  As a borrower
  I want to return books I have borrowed
  So that I can complete my borrowing transactions and make books available to other borrowers

  Rule: R3.1 Returning a title with no hold queue makes the copy Available and removes it from the borrower's account
    #We previously made a "user" returns "book" @Given. We don't want to reuse that for a @When state. That was previously used as a "starting state" where as this will be testing the actions
    #Valid return of a book -> Return only book -> No borrowed titles
    Scenario: Borrower returns their only borrowed title
      Given a new library system
      And "Samir" has borrowed "Recursion"
      And "Samir" is logged in
      When "Samir" returns "Recursion"
      Then "Samir" should have 0 title borrowed
      And "Recursion" should remain available

      #Valid return of a book -> Return one of the books borrowed -> Verify one less borrowed titles
    Scenario: Borrower returns one title while keeping another
      Given a new library system
      And "Ben" has borrowed "Recursion"
      And "Ben" has borrowed "1984"
      And "Ben" is logged in
      When "Ben" returns "Recursion"
      Then "Ben" should have 1 title borrowed
      And "Recursion" should remain available
      And "1984" should remain borrowed by "Ben"

  Rule: R3.2 A borrower with no titles borrowed cannot return a title, and the system reports that no titles are borrowed
    #No books to return -> Reject return process
    Scenario: Borrower cannot return a title with an empty borrowing account
      Given a new library system
      And "Samir" is logged in
      When "Samir" returns "The Hobbit"
      Then "Samir" should have 0 title borrowed
      And the return should be rejected because no titles are borrowed

    #Borrower returned last book -> No more books to return -> Reject second time returning
    Scenario: Borrower cannot return a title after returning their only borrowed title
      Given a new library system
      And "Ben" has borrowed "1984"
      And "Ben" has returned "1984"
      And "Ben" is logged in
      When "Ben" returns "1984"
      Then "Ben" should have 0 title borrowed
      And the return should be rejected because no titles are borrowed

  Rule: R3.3 When a returned title has hold queue, the returned copy becomes Available only to the first borrower in the queue, who is notified
    #Only person in queue -> Book becomes available for the borrower
    Scenario: Returned title becomes available to the only waiting borrower
      Given a new library system
      And "Samir" has borrowed "Gone Girl"
      And "Ben" is first in the hold queue for "Gone Girl"
      And "Samir" is logged in
      When "Samir" returns "Gone Girl"
      Then "Samir" should have 0 title borrowed
      And "Gone Girl" should remain available
      And "Gone Girl" should be available to "Ben"
      And "Ben" should have a recorded hold notification

    #First person in queue -> Book becomes available to the first
    Scenario: Returned title becomes available only to the first of multiple waiting borrowers
      Given a new library system
      And "Samir" has borrowed "Verity"
      And "Ben" is first in the hold queue for "Verity"
      And "Tim" is second in the hold queue for "Verity"
      And "Samir" is logged in
      When "Samir" returns "Verity"
      Then "Verity" should remain available
      And "Verity" should be available to "Ben"
      And "Verity" should be unavailable to "Tim"
      And "Ben" should have a recorded hold notification
      And "Ben" should remain first in the hold queue for "Verity"