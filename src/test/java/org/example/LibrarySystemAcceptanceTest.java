package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

//Create this class to complete all Acceptance Testings for the assignment
public class LibrarySystemAcceptanceTest {

    //========================================================
    // Acceptance Test 1
    //========================================================

    @Test
    void A_TEST_01() {

        //Create a library system that will be used for the duration of this Acceptance Test
        LibrarySystem librarySystem = new LibrarySystem();

        //Find The Great Gatsby in the library and check if it exists
        BookTitle greatGatsby = librarySystem.findBookTitle("The Great Gatsby");
        assertNotNull(greatGatsby);

        //There should only be one physical copy for this acceptance test
        assertEquals(1, greatGatsby.getCopies().size());
        BookCopy greatGatsbyCopy = greatGatsby.getCopies().getFirst();


        //========================================================
        // Borrower1 logs in and borrows The Great Gatsby
        //========================================================

        //Log into system using valid borrower credentials
        librarySystem.login("Samir", "sam.123");
        assertNotNull(librarySystem.getCurrentUser());

        Borrower borrower1 = (Borrower) librarySystem.getCurrentUser();

        //The Great Gatsby should initially be available to Borrower1
        assertEquals("Available", greatGatsby.getAvailabilityForBorrower(borrower1));

        //Check if copy is available
        BookCopy selectedCopy = greatGatsby.getAvailableCopy();
        assertNotNull(selectedCopy);

        //Borrow the available physical copy
        librarySystem.recordBorrowTransaction(borrower1, selectedCopy);
        librarySystem.updateBorrowStatusAfterTransaction(borrower1, selectedCopy);

        //Verify borrowing succeeded (Check if status updated)
        assertTrue(borrower1.getBorrowedBooks().contains(selectedCopy));
        assertEquals(BookStatus.CHECKED_OUT, selectedCopy.getStatus());

        //Grab the confirmation of the book borrow
        assertEquals("Borrowing successful", librarySystem.getBorrowingConfirmation(borrower1, selectedCopy));

        //Borrower1 logs out
        librarySystem.logout();
        assertNull(librarySystem.getCurrentUser());


        //========================================================
        // Borrower2 logs in and sees The Great Gatsby is Checked Out
        //========================================================

        //Log in a different user with different credentials
        librarySystem.login("Ben", "booklover23");
        assertNotNull(librarySystem.getCurrentUser());

        Borrower borrower2 = (Borrower) librarySystem.getCurrentUser();

        //The physical copy should still be checked out
        assertEquals(BookStatus.CHECKED_OUT, greatGatsbyCopy.getStatus());

        //Therefore it should not be available to Borrower2
        assertEquals("Unavailable", greatGatsby.getAvailabilityForBorrower(borrower2));

        //Borrower2 does not borrow or place a hold
        librarySystem.logout();
        assertNull(librarySystem.getCurrentUser());

        //========================================================
        // Borrower1 logs back in and returns The Great Gatsby
        //========================================================

        //Log in with borrower1 credentials again
        librarySystem.login("Samir", "sam.123");
        assertNotNull(librarySystem.getCurrentUser());

        borrower1 = (Borrower) librarySystem.getCurrentUser();

        //Borrower1 should still have The Great Gatsby
        assertTrue(borrower1.getBorrowedBooks().contains(greatGatsbyCopy));

        //Return the book
        librarySystem.processReturn(borrower1, greatGatsbyCopy);

        //Verify return has succeeded. Confirm borrower1 does not have The Great Gatsby. Confirm book is now available
        assertFalse(borrower1.getBorrowedBooks().contains(greatGatsbyCopy));
        assertEquals(BookStatus.AVAILABLE, greatGatsbyCopy.getStatus());

        //Get the confirmation was successful
        assertEquals("Return successful", librarySystem.getReturnConfirmation(borrower1, greatGatsbyCopy));

        //Log out borrower1 and make sure they don't exist
        librarySystem.logout();
        assertNull(librarySystem.getCurrentUser());


        //========================================================
        // Borrower2 logs back in and borrows The Great Gatsby
        //========================================================

        //Log in again using borrower2 credentials
        librarySystem.login("Ben", "booklover23");
        assertNotNull(librarySystem.getCurrentUser());

        borrower2 = (Borrower) librarySystem.getCurrentUser();

        //The returned title should now be available to Borrower2
        assertEquals("Available", greatGatsby.getAvailabilityForBorrower(borrower2));

        //Get the book copy and confirm it exists
        BookCopy availableCopy = greatGatsby.getAvailableCopy();
        assertNotNull(availableCopy);

        //Borrower2 borrows the book
        librarySystem.recordBorrowTransaction(borrower2, availableCopy);

        librarySystem.updateBorrowStatusAfterTransaction(borrower2, availableCopy);

        //Verify Borrower2 now owns the checked-out copy. Confirm book is now checked out
        assertTrue(borrower2.getBorrowedBooks().contains(availableCopy));
        assertEquals(BookStatus.CHECKED_OUT, availableCopy.getStatus());

        //Get confirmation that book has been borrowed
        assertEquals("Borrowing successful", librarySystem.getBorrowingConfirmation(borrower2, availableCopy));

        //Borrower2 logs out
        librarySystem.logout();
        assertNull(librarySystem.getCurrentUser());
    }


    //========================================================
    // Acceptance Test - 2
    //========================================================

    @Test
    void A_TEST_02() {

        LibrarySystem librarySystem = new LibrarySystem();


        //========================================================
        // Borrower1 logs in and borrows The Hobbit
        //========================================================

        //Login with valid borrower credentials
        librarySystem.login("Samir", "sam.123");
        assertNotNull(librarySystem.getCurrentUser());

        //Find borrower and The Hobbit book title from library system
        Borrower borrower1 = (Borrower) librarySystem.getCurrentUser();
        BookTitle theHobbit = librarySystem.findBookTitle("The Hobbit");
        assertNotNull(theHobbit);

        //The Hobbit should initially be available for the borrower (No one has checked it out)
        assertEquals("Available", theHobbit.getAvailabilityForBorrower(borrower1));

        BookCopy hobbitCopy = theHobbit.getAvailableCopy();
        assertNotNull(hobbitCopy);

        //Borrow1 borrows The Hobbit and updates status to CHECKED_OUT
        librarySystem.recordBorrowTransaction(borrower1, hobbitCopy);
        librarySystem.updateBorrowStatusAfterTransaction(borrower1, hobbitCopy);

        //Confirm Borrower1 successfully borrowed it with confirmation message matching
        assertTrue(borrower1.getBorrowedBooks().contains(hobbitCopy));
        assertEquals(BookStatus.CHECKED_OUT, hobbitCopy.getStatus());
        assertEquals("Borrowing successful", librarySystem.getBorrowingConfirmation(borrower1, hobbitCopy));

        //Borrower1 logs out
        librarySystem.logout();
        assertNull(librarySystem.getCurrentUser());

        //========================================================
        // Librarian1 logs in and adds The Great Escape
        //========================================================

        //Provide valid librarian credentials
        librarySystem.login("Ruth", "keep!quiet");
        assertNotNull(librarySystem.getCurrentUser());
        assertTrue(librarySystem.getCurrentUser() instanceof Librarian);

        //The Great Escape should not already exist
        assertNull(librarySystem.findBookTitle("The Great Escape"));

        //Add the new title with its first physical copy (Provide title, author and copyNumber)
        BookTitle greatEscape = librarySystem.createNewBookTitle("The Great Escape", "Paul Brickhill", 21);

        //Confirm the book was added
        assertNotNull(greatEscape);
        assertEquals("The Great Escape", greatEscape.getTitle());
        assertEquals("Paul Brickhill", greatEscape.getAuthor());
        assertTrue(librarySystem.getBookTitles().contains(greatEscape));

        //Confirm there is only 1 copy for the book
        assertEquals(1, greatEscape.getCopies().size());

        //Grab the first copy and verify if it is AVAILABLE
        BookCopy greatEscapeCopy = greatEscape.getCopies().getFirst();
        assertEquals(BookStatus.AVAILABLE, greatEscapeCopy.getStatus());

        //Get confirmation that the book was added to the library system
        assertEquals("Book copy added successfully", librarySystem.getAddBookConfirmation(greatEscapeCopy));

        //Librarian logs out
        librarySystem.logout();
        assertNull(librarySystem.getCurrentUser());


        //========================================================
        // Borrower1 logs back in and borrows The Great Escape
        //========================================================

        //Borrower1 logs in again with valid credentials
        librarySystem.login("Samir", "sam.123");
        assertNotNull(librarySystem.getCurrentUser());
        borrower1 = (Borrower) librarySystem.getCurrentUser();

        //The newly added title should still exist in the library
        BookTitle foundGreatEscape = librarySystem.findBookTitle("The Great Escape");
        assertNotNull(foundGreatEscape);

        //It should be available to Borrower1
        assertEquals("Available", foundGreatEscape.getAvailabilityForBorrower(borrower1));
        BookCopy availableCopy = foundGreatEscape.getAvailableCopy();
        assertNotNull(availableCopy);

        //Borrower1 borrows The Great Escape. Updates the status of book to CHECKED_OUT
        librarySystem.recordBorrowTransaction(borrower1, availableCopy);
        librarySystem.updateBorrowStatusAfterTransaction(borrower1, availableCopy);

        //Check if borrower has book in its borrowed list
        assertTrue(borrower1.getBorrowedBooks().contains(availableCopy));
        assertEquals(BookStatus.CHECKED_OUT, availableCopy.getStatus());

        //Get borrowing confirmation
        assertEquals("Borrowing successful", librarySystem.getBorrowingConfirmation(borrower1, availableCopy));

        //Borrower1 should now have two books:
        //The Hobbit and The Great Escape
        assertEquals(2, borrower1.getBorrowedBookCount());

        //Borrower1 logs out
        librarySystem.logout();
        assertNull(librarySystem.getCurrentUser());
    }
}
