Feature: UC-05 Librarian Remove Book
  As a librarian
  I want to remove physical book copies from the library
  So that I can maintain an accurate library collection

  Rule: R5.1 Removing an Available copy of a title with no hold queue removed that copy from the title
    #Two copies exist for a book -> 1 will be removed
    Scenario: Librarian removes one of two available copies
      Given a new library system
      And "Project Hail Mary" has an additional copy numbered 21
      And "Ruth" is logged in as a librarian
      When "Ruth" removes copy number 21 of "Project Hail Mary"
      Then "Project Hail Mary" should have 1 physical copy
      And copy number 21 of "Project Hail Mary" should not exist
      And copy number 7 of "Project Hail Mary" should be available

    #Two copies exist for a book -> One is checked out -> Available one should be removed
    Scenario: Librarian removes an available copy while another remains checked out
      Given a new library system
      And "Samir" has borrowed "Project Hail Mary"
      And "Project Hail Mary" has an additional copy numbered 22
      And "Rachael" is logged in as a librarian
      When "Rachael" removes copy number 22 of "Project Hail Mary"
      Then "Project Hail Mary" should have 1 physical copy
      And copy number 22 of "Project Hail Mary" should not exist
      And "Project Hail Mary" should remain borrowed by "Samir"

  Rule: R5.2 A librarian cannot remove a Checked Out copy or any copy of a title that has a hold queue
    #If book is checked out -> Cannot remove the copy (As someone has it)
    Scenario: Librarian cannot remove a checked-out copy
      Given a new library system
      And "Samir" has borrowed "Project Hail Mary"
      And "Ruth" is logged in as a librarian
      When "Ruth" removes copy number 7 of "Project Hail Mary"
      Then "Project Hail Mary" should have 1 physical copy
      And "Project Hail Mary" should remain borrowed by "Samir"
      And copy number 7 of "Project Hail Mary" should still exist

    #if there is a queue for a book that is Available -> Cannot remove the books
    Scenario: Librarian cannot remove an available copy when a hold queue exists
      Given a new library system
      And "Samir" has borrowed "Project Hail Mary"
      And "Ben" is first in the hold queue for "Project Hail Mary"
      And "Samir" has returned "Project Hail Mary"
      And "Rachael" is logged in as a librarian
      When "Rachael" removes copy number 7 of "Project Hail Mary"
      Then "Project Hail Mary" should have 1 physical copy
      And copy number 7 of "Project Hail Mary" should be available
      And "Ben" should remain first in the hold queue for "Project Hail Mary"
      And "Project Hail Mary" should have 1 borrower in its hold queue

  Rule: R5.3 Removing the last copy means borrowers no longer see the title
    #Only copy gets removed -> Make sure the book title does not exist in the library -> Borrower collection should not have that title
    Scenario: Librarian removes the only copy of a title
      Given a new library system
      And "Ruth" is logged in as a librarian
      When "Ruth" removes copy number 7 of "Project Hail Mary"
      Then "Project Hail Mary" should no longer exist in the library
      And "Project Hail Mary" should not appear in the borrower collection

    #There were two book copies -> One already removed -> Now remove the second
    Scenario: Librarian removes the final copy after an earlier removal
      Given a new library system
      And "The Hobbit" has an additional copy numbered 21
      And copy number 21 of "The Hobbit" has already been removed
      And "Rachael" is logged in as a librarian
      When "Rachael" removes copy number 16 of "The Hobbit"
      Then "The Hobbit" should no longer exist in the library
      And "The Hobbit" should not appear in the borrower collection