Feature: UC-02 Borrow Book
  As a library borrower
  I want to borrow available book titles
  So that I can read books from the library collection

  Rule: R2.1 Borrowing a title that is Available to the borrower checks out a copy and adds it to the borrower's account
    Scenario: Borrower checks out their first available title
      Given a new library system
      And "Samir" is logged in
      And "The Silent Patient" is available to "Samir"
      When "Samir" borrows "The Silent Patient"
      Then "Samir" should have 1 title borrowed
      And "The Silent Patient" should be checked out by "Samir"
      And a borrowing transaction should be recorded for "Samir" and "The Silent Patient"

    Scenario: Borrower checks out another available title
      Given a new library system
      And "Ben" has borrowed "The Great Gatsby"
      And "Ben" is logged in
      And "1984" is available to "Ben"
      When "Ben" borrows "1984"
      Then "Ben" should have 2 title borrowed
      And "1984" should be checked out by "Ben"
      And "The Great Gatsby" should remain borrowed by "Ben"

  Rule: R2.2 A borrower can have at most 3 titles borrowed at a time

    #Can borrow 0,1,2,3 books (Go to the limit)
    Scenario: Borrower successfully borrows a third title
      Given a new library system
      And "Samir" has borrowed "The Silent Patient"
      And "Samir" has borrowed "1984"
      And "Samir" is logged in
      When "Samir" borrows "Piranesi"
      Then "Samir" should have 3 title borrowed
      And "Piranesi" should be checked out by "Samir"

    #Cannot borrow a 4th book (Above limit)
    Scenario: Borrower cannot borrow a fourth title
      Given a new library system
      And "Ben" has borrowed "The Silent Patient"
      And "Ben" has borrowed "1984"
      And "Ben" has borrowed "Piranesi"
      And "Ben" is logged in
      When "Ben" borrows "The Great Gatsby"
      Then "Ben" should have 3 title borrowed
      And "The Great Gatsby" should remain available
      And no borrowing transaction should be recorded for "Ben" and "The Great Gatsby"

  Rule: R2.3 A title that is not Available to the borrower cannot be
    #Cannot borrow book as someone else has checked it out
    Scenario: Borrower cannot borrow a title when all copies are checked out
      Given a new library system
      And "Samir" has borrowed "The Silent Patient"
      And "Ben" is logged in
      When "Ben" borrows "The Silent Patient"
      Then "Ben" should have 0 title borrowed
      And "The Silent Patient" should remain borrowed by "Samir"
      And no borrowing transaction should be recorded for "Ben" and "The Silent Patient"

    #Cannot borrow book as there is someone ahead of you in the queue
    Scenario: Borrower cannot skip the first borrower in the hold queue
      Given a new library system
      And "Samir" has borrowed "The Silent Patient"
      And "Ben" is first in the hold queue for "The Silent Patient"
      And "Samir" has returned "The Silent Patient"
      And "Tim" is logged in
      When "Tim" borrows "The Silent Patient"
      Then "Tim" should have 0 title borrowed
      And "The Silent Patient" should remain available
      And "Ben" should remain first in the hold queue for "The Silent Patient"
      And no borrowing transaction should be recorded for "Tim" and "The Silent Patient"

  Rule: R2.4 A borrower can place a hold on a title only when no copy of that title is Available
    #Copy not Available -> Place hold
    Scenario: Borrower places a hold when all copies are checked out
      Given a new library system
      And "Samir" has borrowed "The Silent Patient"
      And "Ben" is logged in
      When "Ben" places a hold on "The Silent Patient"
      Then "Ben" should be in the hold queue for "The Silent Patient"
      And "The Silent Patient" should have 1 borrower in its hold queue

    #Copy Available -> Can't place hold
    Scenario: Borrower cannot place a hold when a copy is available
      Given a new library system
      And "Piranesi" is available to "Tim"
      And "Tim" is logged in
      When "Tim" places a hold on "Piranesi"
      Then "Tim" should not be in the hold queue for "Piranesi"
      And "Piranesi" should have 0 borrower in its hold queue
      And "Piranesi" should remain available

  Rule: R2.5 A borrower cannot hold a title they already have on hold or checked out

    #Borrower already placed hold on book. Cannot place hold again (All logic already exists)
    Scenario: Borrower cannot place a duplicate hold on the same title
      Given a new library system
      And "Samir" has borrowed "The Hobbit"
      And "Ben" is first in the hold queue for "The Hobbit"
      And "Ben" is logged in
      When "Ben" places a hold on "The Hobbit"
      Then "Ben" should be in the hold queue for "The Hobbit"
      And "The Hobbit" should have 1 borrower in its hold queue
      And "Ben" should remain first in the hold queue for "The Hobbit"

    #Borrower has borrowed the book. Can't place hold on something they have (All logic exists)
    Scenario: Borrower cannot place a hold on a title they have checked out
      Given a new library system
      And "Samir" has borrowed "The Hobbit"
      And "Samir" is logged in
      When "Samir" places a hold on "The Hobbit"
      Then "Samir" should not be in the hold queue for "The Hobbit"
      And "The Hobbit" should have 0 borrower in its hold queue
      And "The Hobbit" should remain borrowed by "Samir"

  Rule: R2.6 Holds are first-come, first-served: when a copy becomes Available, only the first borrower in the title's hold queue can borrow it, and that borrower is removed from the queue after borrowing the title

    #Hold queue only has 1 borrower waiting -> Only user gets book -> Then queue becomes empty
    Scenario: First borrower borrows a held title with no other borrowers waiting
      Given a new library system
      And "Samir" has borrowed "Frankenstein"
      And "Ben" is first in the hold queue for "Frankenstein"
      And "Samir" has returned "Frankenstein"
      And "Ben" is logged in
      When "Ben" borrows "Frankenstein"
      Then "Ben" should have 1 title borrowed
      And "Frankenstein" should be checked out by "Ben"
      And "Ben" should not be in the hold queue for "Frankenstein"
      And "Frankenstein" should have 0 borrower in its hold queue

    #Hold queue has multiple users -> Only first user in queue gets book -> Queue shifts forward (second becomes first)
    Scenario: First borrower borrows a held title while another borrower remains waiting
      Given a new library system
      And "Samir" has borrowed "Frankenstein"
      And "Ben" is first in the hold queue for "Frankenstein"
      And "Tim" is second in the hold queue for "Frankenstein"
      And "Samir" has returned "Frankenstein"
      And "Ben" is logged in
      When "Ben" borrows "Frankenstein"
      Then "Ben" should have 1 title borrowed
      And "Frankenstein" should be checked out by "Ben"
      And "Ben" should not be in the hold queue for "Frankenstein"
      And "Tim" should remain first in the hold queue for "Frankenstein"
      And "Frankenstein" should have 1 borrower in its hold queue
