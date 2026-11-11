Feature: UC-04 Librarian Add Book
  As a librarian
  I want to add new book titles and copies to the library
  So that borrowers have access to a larger collection of books

  Rule: R4.1 Adding a title that does not exist creates the title with one Available copy, which borrowers can borrow
    #Verify title has been created, there exists only one copy and its availability
    Scenario: Librarian adds a new title with one available copy
      Given a new library system
      And "Ruth" is logged in as a librarian
      When "Ruth" adds "The Great Escape" by "Paul Brickhill" with copy number 21
      Then "The Great Escape" should exist in the library
      And "The Great Escape" should have 1 physical copy
      And copy number 21 of "The Great Escape" should be available

    #Verify newly created title is available to a Borrower
    Scenario: Newly added title is available for borrowing
      Given a new library system
      And "Rachael" is logged in as a librarian
      When "Rachael" adds "Lonesome Dove" by "Larry McMurty" with copy number 22
      Then "Lonesome Dove" should exist in the library
      And "Lonesome Dove" should have 1 physical copy
      And "Lonesome Dove" should be available to "Ben"

  Rule: 4.2 Adding a copy of an existing title with no hold queue adds one more Available copy to that title

    #Add new copy for existing title
    Scenario: Librarian adds a second copy to an available title
      Given a new library system
      And "Ruth" is logged in as a librarian
      When "Ruth" adds "The Hobbit" by "J. R. R. Tolkien" with copy number 21
      Then "The Hobbit" should have 2 physical copies
      And copy number 21 of "The Hobbit" should be available
      And copy number 16 of "The Hobbit" should be available

    #Add a new copy an existing title while it has been checked out
    Scenario: Librarian adds an available copy while the original is checked out
      Given a new library system
      And "Samir" has borrowed "1984"
      And "Rachael" is logged in as a librarian
      When "Rachael" adds "1984" by "George Orwell" with copy number 22
      Then "1984" should have 2 physical copies
      And copy number 22 of "1984" should be available
      And "1984" should remain borrowed by "Samir"
      And "1984" should be available to "Ben"

  Rule: 4.3 A copy cannot be added while the title has a hold queue
    #Borrower in queue -> Don't add book
    Scenario: Librarian cannot add a copy when one borrower is waiting
      Given a new library system
      And "Samir" has borrowed "The Hobbit"
      And "Ben" is first in the hold queue for "The Hobbit"
      And "Ruth" is logged in as a librarian
      When "Ruth" adds "The Hobbit" by "J. R. R. Tolkien" with copy number 21
      Then "The Hobbit" should have 1 physical copy
      And copy number 21 of "The Hobbit" should not exist
      And "The Hobbit" should have 1 borrower in its hold queue
      And "Ben" should remain first in the hold queue for "The Hobbit"

    #Multiple borrowers in queue -> Don't add book
    Scenario: Librarian cannot add a copy when multiple borrowers are waiting
      Given a new library system
      And "Samir" has borrowed "1984"
      And "Ben" is first in the hold queue for "1984"
      And "Tim" is second in the hold queue for "1984"
      And "Rachael" is logged in as a librarian
      When "Rachael" adds "1984" by "George Orwell" with copy number 22
      Then "1984" should have 1 physical copy
      And copy number 22 of "1984" should not exist
      And "1984" should have 2 borrower in its hold queue
      And "Ben" should remain first in the hold queue for "1984"