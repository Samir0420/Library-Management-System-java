package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

//Create this class to complete all Acceptance Testings for the assignment
public class LibrarySystemAcceptanceTest {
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
}
