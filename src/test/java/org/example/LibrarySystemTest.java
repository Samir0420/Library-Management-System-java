package org.example;

import java.awt.print.Book;
import java.util.ArrayList;

//Import the @Test annotation from JUnit to indicate when method is a test
import org.junit.jupiter.api.Test;

//Import JUnit assertion methods such as assertEquals()
import static org.junit.jupiter.api.Assertions.*;

public class LibrarySystemTest {

    //RESP-01: System book collection initialization

    //RESP_01_test_1() - System initializes with 20 book titles
    @Test
    void RESP_01_test_1() {
        //Create new library system with 20 initialized starting books
        LibrarySystem librarySystem = new LibrarySystem();

        //The system should have 20 book titles at the start
        int numberOfBookTitles = librarySystem.getBookTitles().size();

        //Confirm if there are 20 books
        assertEquals(20, numberOfBookTitles);
    }

    //RESP_01_test_2() - Each initialized book title has exactly one copy
    @Test
    void RESP_01_test_2() {
        //Create new library system with 20 initialized starting books
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the starting collection was initialized
        assertEquals(20, librarySystem.getBookTitles().size());

        //Every starting book title should have exactly one copy
        for (BookTitle bookTitle : librarySystem.getBookTitles()) {
            int numberOfCopies = bookTitle.getCopies().size();

            //Check if each book has 1 copy
            assertEquals(1, numberOfCopies);
        }
    }

    //RESP_01_test_3() - Each initialized book copy has status AVAILABLE
    @Test
    void RESP_01_test_3() {
        //Create new library system with 20 initialized starting books
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the starting collection was initialized
        assertEquals(20, librarySystem.getBookTitles().size());

        //Every starting book copy should have status AVAILABLE
        for (BookTitle bookTitle : librarySystem.getBookTitles()) {
            BookCopy bookCopy = bookTitle.getCopies().getFirst();

            //Confirm if each book is AVAILABLE
            assertEquals(BookStatus.AVAILABLE, bookCopy.getStatus());
        }
    }

    //RESP_01_test_4() - Each initialized book copy number is unique
    @Test
    void RESP_01_test_4() {
        //Create new library system with 20 initialized starting books
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the starting collection was initialized
        assertEquals(20, librarySystem.getBookTitles().size());

        //Check every pair of book copies to make sure no two copies have the same copy number
        for (int i = 0; i < librarySystem.getBookTitles().size(); i++) {

            //Get book copy number of the first book
            BookCopy currentBookCopy = librarySystem.getBookTitles().get(i).getCopies().getFirst();

            for (int j = i + 1; j < librarySystem.getBookTitles().size(); j++) {

                //Loop through each other book other that current book
                BookCopy otherBookCopy = librarySystem.getBookTitles().get(j).getCopies().getFirst();

                //Compare copyNumbers of the books to make sure unique
                boolean copyNumbersAreDifferent = currentBookCopy.getCopyNumber() != otherBookCopy.getCopyNumber();

                assertEquals(true, copyNumbersAreDifferent);
            }
        }
    }

    //RESP_02_test_1() - System initializes with 5 borrower accounts
    @Test
    void RESP_02_test_1() {
        //Create a new library
        LibrarySystem librarySystem = new LibrarySystem();

        //Store how many borrowers exist
        int borrowerCount = librarySystem.getBorrowers().size();

        //Confirm there are 5 borrower accounts
        assertEquals(5, borrowerCount);
    }

    //RESP_02_test_2() - System initializes with 2 librarian accounts
    @Test
    void RESP_02_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Store the number of librarians
        int librarianCount = librarySystem.getLibrarians().size();

        //Confirm there are 2 librarians
        assertEquals(2, librarianCount);

    }

    //RESP_02_test_3() - Confirm if borrower account has a username and password
    @Test
    void RESP_02_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the 5 borrower accounts were initialized
        assertEquals(5, librarySystem.getBorrowers().size());

        //Go through each borrower in the system
        for (Borrower borrower : librarySystem.getBorrowers()) {

            //Check if username and password not null
            assertNotNull(borrower.getUsername());
            assertNotNull(borrower.getPassword());
        }
    }

    //RESP_02_test_4() - Confirm librarian account has a username and password
    @Test
    void RESP_02_test_4() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the 2 librarian accounts were initialized
        assertEquals(2, librarySystem.getLibrarians().size());

        //Go through each borrower in the system
        for (Librarian librarian : librarySystem.getLibrarians()) {

            //Check if username and password not null
            assertNotNull(librarian.getUsername());
            assertNotNull(librarian.getPassword());
        }
    }

    //RESP_03_test_1() - Authenticate username and password for a valid borrower
    @Test
    void RESP_03_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Use initialized borrower username and password
        User validUser = librarySystem.authenticateUser("Samir","sam.123");

        //Confirm if the user was authenticated with the username and password provided
        assertNotNull(validUser);

        //As we can have a librarian and borrower let us check if validUser is a borrower (Give borrower permissions if true)
        assertEquals(true, validUser instanceof Borrower);
    }

    //RESP_03_test_2() - Authenticate username and password for a valid librarian
    @Test
    void RESP_03_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Use initialized librarian username and password
        User validUser = librarySystem.authenticateUser("Ruth","keep!quiet");

        //Confirm if the user was authenticated with the username and password provided
        assertNotNull(validUser);

        //As we can have a librarian and borrower let us check if validUser is a librarian (Give librarian permissions if true)
        assertEquals(true, validUser instanceof Librarian);
    }

    //RESP_03_test_3() - If invalid username -> Reject!
    @Test
    void RESP_03_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Call the authenticateUser method with username and passwords passed in
        //Username is incorrect, password is correct
        User validUser = librarySystem.authenticateUser("blahblah", "sam.123");

        //Check if username is null (if authenticateUser returns null means the input did not match with what is stored)
        assertNull(validUser);
    }

    //RESP_03_test_4() - If valid username BUT incorrect password -> Reject!
    @Test
    void RESP_03_test_4() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Call the authenticateUser method with username and passwords passed in
        //Username is correct and password is incorrect
        User validUser = librarySystem.authenticateUser("Samir", "blahblah");

        //Check if password is null (if authenticateUser returns null means the input did not match with what is stored)
        assertNull(validUser);
    }

    //RESP_04_test_1() - Valid borrower becomes the currentUser for session
    @Test
    void RESP_04_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //log in using valid borrower credentials
        librarySystem.login("Samir", "sam.123");

        User currentUser = librarySystem.getCurrentUser();

        //Confirm that currentUser is same as user passed (will fail as getter returns null)
        assertNotNull(currentUser);

        //Confirm that the current user is the correct borrower
        assertEquals("Samir", currentUser.getUsername());

    }

    //RESP_04_test_2() - Valid librarian becomes currentUser for the session
    @Test
    void RESP_04_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //log in using valid borrower credentials
        librarySystem.login("Ruth", "keep!quiet");

        User currentUser = librarySystem.getCurrentUser();

        //Confirm that currentUser is same as user passed
        assertNotNull(currentUser);

        //Confirm that the current user is the correct borrower
        assertEquals("Ruth", currentUser.getUsername());

    }

    //RESP_04_test_3() - Invalid credentials will not be set to current user session
    @Test
    void RESP_04_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Provide incorrect credentials to log into the system
        librarySystem.login("blah", "blahblah");

        User currentUser = librarySystem.getCurrentUser();

        //Check if user is null (null means user is incorrect)
        assertNull(currentUser);
    }

    //RESP_05_test_1() - If user Borrower -> Provide borrower operations
    @Test
    void RESP_05_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Pass in valid borrower credentials
        librarySystem.login("Samir", "sam.123");

        ArrayList<String> operations = librarySystem.getAvailableOperations();

        //Confirm borrower received correct operations
        assertEquals(3, operations.size());
        assertEquals("Borrow Book", operations.getFirst());
        assertEquals("Return Book", operations.get(1));
        assertEquals("Log Out", operations.get(2));
    }

    //RESP_05_test_2() - If user Librarian -> Provide librarian operations
    @Test
    void RESP_05_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Pass in valid librarian credebtials
        librarySystem.login("Ruth", "keep!quiet");

        ArrayList<String> operations = librarySystem.getAvailableOperations();

        //Confirm librarian received correct operations
        assertEquals(3, operations.size());
        assertEquals("Add Book", operations.getFirst());
        assertEquals("Remove Book", operations.get(1));
        assertEquals("Log Out", operations.get(2));
    }

    //RESP_05_test_3() - If no user logged in -> No operations provided
    @Test
    void RESP_05_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        ArrayList<String> operations = librarySystem.getAvailableOperations();

        //No user is logged in, so no role operations should be available
        assertEquals(0, operations.size());
    }

    //RESP_06_test_1() - First borrower in hold queue receives notification when copy is available
    @Test
    void RESP_06_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Place borrower first in the hold queue
        bookTitle.getBookHoldingQueue().add(borrower);

        //Store the notification that will be displayed to the borrower
        String notification = librarySystem.getHoldInfo(borrower);

        //Borrower should be notified that their held book is available
        assertEquals("Held book is available", notification);
    }

    //RESP_06_test_2() - Borrower does not receive notification when they are not first in queue
    @Test
    void RESP_06_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower firstBorrower = librarySystem.getBorrowers().getFirst();
        Borrower secondBorrower = librarySystem.getBorrowers().get(1);

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Add two borrowers to the hold queue
        bookTitle.getBookHoldingQueue().add(firstBorrower);
        bookTitle.getBookHoldingQueue().add(secondBorrower);

        //Store notification that will be displayed to the secondBorrower
        String notification = librarySystem.getHoldInfo(secondBorrower);

        //Check if secondBorrower gets notification
        assertNull(notification);
    }

    //RESP_06_test_3() - First borrower receives no notification when no copy is available
    @Test
    void RESP_06_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Place borrower first in the hold queue
        bookTitle.getBookHoldingQueue().add(borrower);

        //Make the only copy unavailable
        bookTitle.getCopies().getFirst().setStatus(BookStatus.CHECKED_OUT);

        String notification = librarySystem.getHoldInfo(borrower);

        //There is no available copy, so no notification should be provided
        assertNull(notification);

    }

    //RESP_06_test_4() - Borrower with no hold receives no notification
    @Test
    void RESP_06_test_4() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab the first borrower at index 0
        Borrower borrower = librarySystem.getBorrowers().getFirst();

        String notification = librarySystem.getHoldInfo(borrower);

        //Borrower is not waiting for any title so notificatio should be sent
        assertNull(notification);
    }

    //RESP_07_test_1() - New borrower starts with 0 borrowed books
    @Test
    void RESP_07_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab the first borrower from the list
        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Get the count of how many books the borrower has checked out
        int borrowedBookCount = borrower.getBorrowedBookCount();

        //New borrower should start with 0 books borrowed
        assertEquals(0, borrowedBookCount);
    }

    //RESP_07_test_2() - Borrower with one borrowed book has count of 1
    @Test
    void RESP_07_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab the first borrower
        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Grab the first copy of the book
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //The borrower will now borrow the book
        borrower.addBorrowedBook(bookCopy);

        int borrowedBookCount = borrower.getBorrowedBookCount();

        //Borrower should now have 1 book borrowed
        assertEquals(1, borrowedBookCount);
    }

    //RESP_07_test_3() - Borrowed-book count matches the number of borrowed books
    @Test
    void RESP_07_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Grab the first copy of the book
        BookCopy firstBookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Grab the second copy of the book
        BookCopy secondBookCopy = librarySystem.getBookTitles().get(1).getCopies().getFirst();

        //Add two borrowed books
        borrower.addBorrowedBook(firstBookCopy);
        borrower.addBorrowedBook(secondBookCopy);

        //Grab the count of books borrowed by borrower
        int borrowedBookCount = borrower.getBorrowedBookCount();

        //Borrower should now have 2 borrowed books
        assertEquals(2, borrowedBookCount);
    }

    //RESP_08_test_1() - System provides all book titles in the collection
    @Test
    void RESP_08_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Get the number of book titles available in the collection
        int numofBookTitles = librarySystem.getBookTitles().size();

        //Confirm all 20 book titles are provided
        assertEquals(20, numofBookTitles);

    }

    //RESP_08_test_2() - Each book title provides title and author information
    @Test
    void RESP_08_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the collection contains the initialized books
        assertEquals(20, librarySystem.getBookTitles().size());

        //Loop through each book title in out collection
        for(BookTitle bookTitle : librarySystem.getBookTitles()) {
            //Check if book has a title and author
            assertNotNull(bookTitle.getTitle());
            assertNotNull(bookTitle.getAuthor());
        }
    }

    //RESP_08_test_3() - Each book title provides availability information for the borrower
    @Test
    void RESP_08_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Make sure the collection contains the initialized books
        assertEquals(20, librarySystem.getBookTitles().size());

        //Loop through each title from all book titles
        for (BookTitle bookTitle : librarySystem.getBookTitles()) {

            //Store the availability for the borrower (Is book available for Borrower?)
            String availability = bookTitle.getAvailabilityForBorrower(borrower);

            //Availability information should be provided
            assertNotNull(availability);

            //Availability should eventually be either Available or Unavailable. Cannot be NULL
            assertTrue(availability.equals("Available") || availability.equals("Unavailable"));
        }
    }

    //RESP_09_test_1() - Available copy and no hold queue means title is available
    @Test
    void RESP_09_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab the borrower and book title from array
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Store the availability of the book for the borrower
        String availability = bookTitle.getAvailabilityForBorrower(borrower);

        //Check if the book is available
        assertEquals("Available", availability);
    }


    //RESP_09_test_2() - No available copies means title is unavailable
    @Test
    void RESP_09_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Make the only copy unavailable
        bookTitle.getCopies().getFirst().setStatus(BookStatus.CHECKED_OUT);

        String availability = bookTitle.getAvailabilityForBorrower(borrower);

        assertEquals("Unavailable", availability);
    }


    //RESP_09_test_3() - First borrower in hold queue can borrow an available copy
    @Test
    void RESP_09_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Put this borrower first in the hold queue
        bookTitle.getBookHoldingQueue().add(borrower);

        String availability = bookTitle.getAvailabilityForBorrower(borrower);

        assertEquals("Available", availability);
    }


    //RESP_09_test_4() - Borrower cannot borrow when another borrower is first in queue
    @Test
    void RESP_09_test_4() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab two individuals that want to borrow the same book
        Borrower firstBorrower = librarySystem.getBorrowers().getFirst();
        Borrower secondBorrower = librarySystem.getBorrowers().get(1);

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Another borrower is first in the queue
        bookTitle.getBookHoldingQueue().add(firstBorrower);
        bookTitle.getBookHoldingQueue().add(secondBorrower);

        String availability = bookTitle.getAvailabilityForBorrower(secondBorrower); //Now getAvailability for borrower checks if first borrower in queue is the same as borrowr passed for availability. If not, the return unavailable

        assertEquals("Unavailable", availability);
    }

    //RESP_10_test_1() - System records the borrower's selected book title
    @Test
    void RESP_10_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Just grab the first book in librarySystem
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Select the book title
        librarySystem.selectBookTitle(bookTitle);

        //Confirm if book has been recorded
        assertEquals(bookTitle, librarySystem.getSelectedBookTitle());


    }

    //RESP_10_test_2() - Borrowing details include the selected title and author
    @Test
    void RESP_10_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        librarySystem.selectBookTitle(bookTitle);

        //Store the string with all borrowing details with the given borrower
        String details = librarySystem.getBorrowingDetails(borrower);

        //System.out.println(details); //Used for testing output

        //Confirm if the details contain book title
        assertTrue(details.contains(bookTitle.getTitle()));

        //Confirm if the details contains author name
        assertTrue(details.contains(bookTitle.getAuthor()));

    }

    //RESP_10_test_3() - Borrowing details include availability for the borrower
    @Test
    void RESP_10_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Get borrower and bookTitle info
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        librarySystem.selectBookTitle(bookTitle);

        //Store the borrowing details
        String details = librarySystem.getBorrowingDetails(borrower);

        //System.out.println(details); //Used for testing

        //Confirm availability information is included
        assertTrue(details.contains("Available"));
    }

    //RESP_11_test_1() - Check if borrower with 0 books can borrow another book
    @Test
    void RESP_11_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab the first borrower. When initialized their borrowedBooks array will be empty
        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //New borrower has 0 borrowed books and should be eligible to borrow
        assertTrue(borrower.canBorrowBook()); //Will pass now as 0 < 3
    }

    //RESP_11_test_2() - Check if borrower with 2 books can still borrow another book
    @Test
    void RESP_11_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Grab two different book copies from collection
        BookCopy firstBookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();
        BookCopy secondBookCopy = librarySystem.getBookTitles().get(1).getCopies().getFirst();

        //Give the borrower two books by adding to their array
        borrower.addBorrowedBook(firstBookCopy);
        borrower.addBorrowedBook(secondBookCopy);

        //Borrower is below the limit of 3
        assertTrue(borrower.canBorrowBook()); //Will pass now as 2 < 3
    }

    //RESP_11_test_3() - Check if borrower with 3 books is stopped from borrowing more (Hits limit)
    @Test
    void RESP_11_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //This time grab 3 books and add them to borrower list (Should now hit limit)
        BookCopy firstBookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();
        BookCopy secondBookCopy = librarySystem.getBookTitles().get(1).getCopies().getFirst();
        BookCopy thirdBookCopy = librarySystem.getBookTitles().get(2).getCopies().getFirst();

        //Give the borrower three books
        borrower.addBorrowedBook(firstBookCopy);
        borrower.addBorrowedBook(secondBookCopy);
        borrower.addBorrowedBook(thirdBookCopy);

        //Borrower has reached the borrowing limit
        assertFalse(borrower.canBorrowBook()); //Will check if 3 borrowed books < 3 book limit -> Return false -> Assert passes
    }

    //RESP_12_test_1() - Available copy of a title is selected
    @Test
    void RESP_12_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Get the actual copy belonging to this title
        BookCopy expectedBookCopy = bookTitle.getCopies().getFirst();

        //Ask the title to select an available copy
        BookCopy selectedBookCopy = bookTitle.getAvailableCopy(); //Will find the first available copy for selected book title

        //Confirm the correct available copy was selected
        assertEquals(expectedBookCopy, selectedBookCopy);
    }

    //RESP_12_test_2() - System selects an available copy when another copy is checked out
    @Test
    void RESP_12_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Get the original copy and make it unavailable
        BookCopy firstBookCopy = bookTitle.getCopies().getFirst();
        firstBookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Create a new bookCopy using class and pass in a copy number
        BookCopy availableBookCopy = new BookCopy(67);

        //For our selected book title, add the new copy
        bookTitle.getCopies().add(availableBookCopy);

        //Select an available copy
        BookCopy selectedBookCopy = bookTitle.getAvailableCopy(); //Will loop through all copies and find the next copy with status AVAILABLE

        //Confirm the available copy was selected
        assertEquals(availableBookCopy, selectedBookCopy);
    }

    //RESP_12_test_3() - No copy is selected when all copies are checked out
    @Test
    void RESP_12_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Make the only copy unavailable
        bookTitle.getCopies().getFirst().setStatus(BookStatus.CHECKED_OUT);

        BookCopy selectedBookCopy = bookTitle.getAvailableCopy();

        //No available physical copy should be selected
        assertNull(selectedBookCopy); //Will now return null
    }

    //RESP_13_test_1() - Transaction records the borrower
    @Test
    void RESP_13_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Select the first borrower selecting the first book with first copy
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Pass in the borrower and bookCopy to record a transaction
        librarySystem.recordBorrowTransaction(borrower, bookCopy);

        //Get the first transaction recorded
        BorrowTransaction transaction = librarySystem.getBorrowTransactions().getFirst();

        //Confirm the transaction records the correct borrower
        assertEquals(borrower, transaction.getBorrower());
    }

    //RESP_13_test_2() - Transaction records the physical book copy
    @Test
    void RESP_13_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Pass in the borrower and bookCopy to record a transaction
        librarySystem.recordBorrowTransaction(borrower, bookCopy);

        //Get the first transaction record
        BorrowTransaction transaction = librarySystem.getBorrowTransactions().getFirst();

        //Confirm the transaction records the correct book copy
        assertEquals(bookCopy, transaction.getBookCopy());
    }

    //RESP_13_test_3() - System stores the borrowing transaction
    @Test
    void RESP_13_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Pass in the borrower and bookCopy to record a transaction
        librarySystem.recordBorrowTransaction(borrower, bookCopy);

        //Confirm one borrowing transaction has been stored
        assertEquals(1, librarySystem.getBorrowTransactions().size());
    }

    //RESP_14_test_1() - Borrowed copy is added to the borrower's account
    @Test
    void RESP_14_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Take borrower and bookCopy -> Update the array where each borrower keeps track of all their borrowed books
        librarySystem.updateBorrowStatusAfterTransaction(borrower, bookCopy);

        //Confirm the borrower now has the borrowed copy by checking array size
        assertEquals(1, borrower.getBorrowedBooks().size());

        //Confirm the correct copy was added
        assertEquals(bookCopy, borrower.getBorrowedBooks().getFirst());
    }

    //RESP_14_test_2() - Borrowed copy status changes to CHECKED_OUT
    @Test
    void RESP_14_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Starting copy should be available
        assertEquals(BookStatus.AVAILABLE, bookCopy.getStatus());

        //Take borrower and bookCopy -> Update the array where each borrower keeps track of all their borrowed books
        librarySystem.updateBorrowStatusAfterTransaction(borrower, bookCopy);

        //Confirm the borrowed copy is now checked out
        assertEquals(BookStatus.CHECKED_OUT, bookCopy.getStatus());
    }

    //RESP_15_test_1() - Borrower is removed from hold queue after borrowing book. Name should not be there
    @Test
    void RESP_15_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab borrowe and book info
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Add borrower to the hold queue
        bookTitle.getBookHoldingQueue().add(borrower);

        //Remove borrower after successful borrowing
        librarySystem.removeBorrowerFromHoldQueue(borrower, bookTitle);

        //Confirm the borrower was removed from the queue
        assertFalse(bookTitle.getBookHoldingQueue().contains(borrower)); //Will pass as name does not show in array
    }

    //RESP_15_test_2() - Next borrower becomes first after current borrower is removed
    @Test
    void RESP_15_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab two borrowe information (Used to show that second borrower moved up in queue
        Borrower firstBorrower = librarySystem.getBorrowers().getFirst();
        Borrower secondBorrower = librarySystem.getBorrowers().get(1);

        //Grab book info
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Add two borrowers to the hold queue
        bookTitle.getBookHoldingQueue().add(firstBorrower);
        bookTitle.getBookHoldingQueue().add(secondBorrower);

        //First borrower successfully borrows the title so remove borrower
        librarySystem.removeBorrowerFromHoldQueue(firstBorrower, bookTitle);

        //Confirm only one borrower remains
        assertEquals(1, bookTitle.getBookHoldingQueue().size()); //Will pass as first borrower removed

        //Confirm the second borrower is now first in the queue
        assertEquals(secondBorrower, bookTitle.getBookHoldingQueue().getFirst());  //Index shifts to the left by 1 as first borrower was removed
    }

    //RESP_16_test_1() - Borrower can place hold when no copy is available
    @Test
    void RESP_16_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Make the only copy unavailable for test purposes
        bookTitle.getCopies().getFirst().setStatus(BookStatus.CHECKED_OUT);

        //Borrower should be allowed to place a hold when book title is unavailable
        assertTrue(bookTitle.canPlaceHold(borrower));
    }

    //RESP_16_test_2() - Borrower cannot place hold when a copy is available
    @Test
    void RESP_16_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Starting copy is AVAILABLE -> Should be able to place a hold
        assertFalse(bookTitle.canPlaceHold(borrower));
    }

    //RESP_16_test_3() - Borrower cannot place duplicate hold
    @Test
    void RESP_16_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Make book title unavailable
        bookTitle.getCopies().getFirst().setStatus(BookStatus.CHECKED_OUT);

        //Add borrower to the holding queue for the book
        bookTitle.getBookHoldingQueue().add(borrower);

        //Borrower should not be eligible for another hold as they are already in the queue (Extension of 6a)
        assertFalse(bookTitle.canPlaceHold(borrower));
    }

    //RESP_16_test_4() - Borrower cannot hold a title they already have checked out
    @Test
    void RESP_16_test_4() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab borrower information and book title/copy
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Borrower already has this copy checked out update status
        bookCopy.setStatus(BookStatus.CHECKED_OUT);
        //Update borrower to have that bookCopy
        borrower.addBorrowedBook(bookCopy);

        //Borrower should not be allowed to place a hold on the same title if they are the one borrowing the book
        assertFalse(bookTitle.canPlaceHold(borrower));
    }

    //RESP_16_test_5() - Borrower at 3-book limit may still place a hold
    @Test
    void RESP_16_test_5() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab borrower
        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Give borrower three different books
        borrower.addBorrowedBook(librarySystem.getBookTitles().getFirst().getCopies().getFirst());
        borrower.addBorrowedBook(librarySystem.getBookTitles().get(1).getCopies().getFirst());
        borrower.addBorrowedBook(librarySystem.getBookTitles().get(2).getCopies().getFirst());

        //Use a different book title for the hold
        BookTitle holdTitle = librarySystem.getBookTitles().get(3);

        //Make this 4th book unavailable -> Someone has already borrowed it
        holdTitle.getCopies().getFirst().setStatus(BookStatus.CHECKED_OUT);

        //Borrower may still place a hold even though they already have 3 books
        assertTrue(holdTitle.canPlaceHold(borrower));
    }

    //RESP_17_test_1() - Eligible borrower is added to the hold queue after validating
    @Test
    void RESP_17_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Make the title unavailable so a hold is allowed
        bookTitle.getCopies().getFirst().setStatus(BookStatus.CHECKED_OUT);

        //Place the borrower on hold
        bookTitle.placeHold(borrower);

        //Confirm borrower was added to the queue
        assertTrue(bookTitle.getBookHoldingQueue().contains(borrower)); //Will fail as placeHold function not implemented
    }

    //RESP_17_test_2() - Ineligible borrower is not added to the hold queue
    @Test
    void RESP_17_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //The starting copy is AVAILABLE, so a hold should not be allowed
        bookTitle.placeHold(borrower);

        //Confirm borrower was not added
        assertFalse(bookTitle.getBookHoldingQueue().contains(borrower));
    }

    //RESP_18_test_1() - Borrower with 3 books is rejected
    @Test
    void RESP_18_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Give the borrower three books
        borrower.addBorrowedBook(librarySystem.getBookTitles().getFirst().getCopies().getFirst());
        borrower.addBorrowedBook(librarySystem.getBookTitles().get(1).getCopies().getFirst());
        borrower.addBorrowedBook(librarySystem.getBookTitles().get(2).getCopies().getFirst());

        //Borrower has reached the maximum limit -> Should return false
        assertFalse(librarySystem.canBorrowSelectedBook(borrower));
    }

    //RESP_18_test_2() - Borrower with fewer than 3 books is allowed
    @Test
    void RESP_18_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Give the borrower two books
        borrower.addBorrowedBook(librarySystem.getBookTitles().getFirst().getCopies().getFirst());
        borrower.addBorrowedBook(librarySystem.getBookTitles().get(1).getCopies().getFirst());

        //Borrower is still below the maximum limit -> Should be allowed to borrow the book
        assertTrue(librarySystem.canBorrowSelectedBook(borrower));
    }

    //RESP_19_test_1() - Successfully borrowing book results in confirmation
    @Test
    void RESP_19_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab borrower and book info
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Complete the borrowing update
        librarySystem.updateBorrowStatusAfterTransaction(borrower, bookCopy);

        //Store the confirmation message
        String confirmation = librarySystem.getBorrowingConfirmation(borrower, bookCopy);

        //Confirm successful borrowing message is provided
        assertEquals("Borrowing successful", confirmation); //Will fail as messages don't match
    }

    //RESP_19_test_2() - Unsuccessful/incomplete borrowing provides no confirmation
    @Test
    void RESP_19_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab borrower and book info
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Grab the confirmation message -> Results in error
        String confirmation = librarySystem.getBorrowingConfirmation(borrower, bookCopy);

        //Error confirmation should be thrown
        assertEquals("Error borrowing book", confirmation); //Will fail as messages don't match
    }

    //RESP_20_test_1() - Borrower with no borrowed books has an empty list
    @Test
    void RESP_20_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Store the list of all borrowed books of the borrower
        ArrayList<BookCopy> borrowedBooks = librarySystem.getBorrowedBooksFor(borrower);

        //Borrower should have no books available to return
        assertEquals(0, borrowedBooks.size());
    }

    //RESP_20_test_2() - Borrower returns the correct currently borrowed books
    @Test
    void RESP_20_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Grab two books
        BookCopy firstBookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();
        BookCopy secondBookCopy = librarySystem.getBookTitles().get(1).getCopies().getFirst();

        //Add two books to the borrower's account
        borrower.addBorrowedBook(firstBookCopy);
        borrower.addBorrowedBook(secondBookCopy);

        ArrayList<BookCopy> borrowedBooks = librarySystem.getBorrowedBooksFor(borrower);

        //Confirm both borrowed books are provided
        assertEquals(2, borrowedBooks.size());

        assertTrue(borrowedBooks.contains(firstBookCopy));
        assertTrue(borrowedBooks.contains(secondBookCopy));
    }

    //RESP_21_test_1() - Returned book is removed from borrower's borrowed books list
    @Test
    void RESP_21_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab borrower and bookCopy info
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Set up the book as currently borrowed
        borrower.addBorrowedBook(bookCopy);
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Return the book
        librarySystem.processReturn(borrower, bookCopy); //Won't do anything as logic has not been implemented

        //The borrower should no longer have this book -> Return false when looking for book
        assertFalse(borrower.getBorrowedBooks().contains(bookCopy)); //Test will fail as book will still be in list and remove did not happen
    }

    //RESP_21_test_2() - Returned book becomes available
    @Test
    void RESP_21_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Set up the book as currently borrowed
        borrower.addBorrowedBook(bookCopy);
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Return the book
        librarySystem.processReturn(borrower, bookCopy);

        //The returned physical copy should now be available
        assertEquals(BookStatus.AVAILABLE, bookCopy.getStatus()); //Will fail as book not returned and status not changed
    }

    //RESP_22_test_1() - First borrower in hold queue receives availability
    @Test
    void RESP_22_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        Borrower firstBorrower = librarySystem.getBorrowers().getFirst();

        //Book was previously checked out
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Borrower places a hold while the title is unavailable
        bookTitle.placeHold(firstBorrower);

        //Book is returned and becomes available
        bookCopy.setStatus(BookStatus.AVAILABLE);

        //Check who the next borrower is for the book that got passed
        Borrower nextBorrower = librarySystem.getNextBorrowerForAvailableBook(bookTitle);

        //See if the next borrower in queue for the book matches with selected borrower
        assertEquals(firstBorrower, nextBorrower);
    }

    //RESP_22_test_2() - First borrower is selected when multiple borrowers are waiting
    @Test
    void RESP_22_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Create a scenario with two borrowers waiting
        Borrower firstBorrower = librarySystem.getBorrowers().getFirst();
        Borrower secondBorrower = librarySystem.getBorrowers().get(1);

        //Make the title unavailable so holds can be placed
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Place borrowers into the hold queue in order
        bookTitle.placeHold(firstBorrower);
        bookTitle.placeHold(secondBorrower);

        //Returned book becomes available
        bookCopy.setStatus(BookStatus.AVAILABLE);

        //Use method to determine who is next in line to borrow the book
        Borrower nextBorrower = librarySystem.getNextBorrowerForAvailableBook(bookTitle);

        //Make sure the firstBorrower is also the same person waiting for the book
        assertEquals(firstBorrower, nextBorrower);
    }

    //RESP_22_test_3() - No hold queue means there is no next borrower
    @Test
    void RESP_22_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Book is available but nobody is waiting on hold
        bookCopy.setStatus(BookStatus.AVAILABLE);

        //Look for who the next borrower is -> Should be no one as queue is empty
        Borrower nextBorrower = librarySystem.getNextBorrowerForAvailableBook(bookTitle);

        //There should be no borrower waiting for this book
        assertNull(nextBorrower);
    }

    //RESP_23_test_1() - First borrower is recorded for notification
    @Test
    void RESP_23_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Make title unavailable so borrower can place a hold
        bookCopy.setStatus(BookStatus.CHECKED_OUT);
        bookTitle.placeHold(borrower);

        //Returned book becomes available
        bookCopy.setStatus(BookStatus.AVAILABLE);

        //Record who should be notified
        librarySystem.recordHoldNotification(bookTitle);

        //The waiting borrower should be recorded
        assertTrue(librarySystem.getHoldNotifications().contains(borrower));
    }

    //RESP_23_test_2() - Only first borrower in queue is recorded
    @Test
    void RESP_23_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Test scenario using multiple borrowers waiting
        Borrower firstBorrower = librarySystem.getBorrowers().getFirst();
        Borrower secondBorrower = librarySystem.getBorrowers().get(1);

        //Make title unavailable so holds can be placed
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Add both to the queue
        bookTitle.placeHold(firstBorrower);
        bookTitle.placeHold(secondBorrower);

        //Returned book becomes available
        bookCopy.setStatus(BookStatus.AVAILABLE);

        librarySystem.recordHoldNotification(bookTitle);

        //Store the notification
        ArrayList<Borrower> notifications =
                librarySystem.getHoldNotifications();

        //Only one borrower should be recorded
        assertEquals(1, notifications.size());

        //It must be the first borrower in the hold queue. Validaite if names match
        assertEquals(firstBorrower, notifications.getFirst());
    }

    //RESP_23_test_3() - No hold queue means nobody is recorded
    @Test
    void RESP_23_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Book is available and nobody is waiting
        bookCopy.setStatus(BookStatus.AVAILABLE);

        //Store the name of the person waiting -> Should be no one
        librarySystem.recordHoldNotification(bookTitle);

        //Nobody should need a notification as no one is waiting
        assertEquals(0, librarySystem.getHoldNotifications().size());
    }

    //RESP_24_test_1() - Borrower with no borrowed books cannot return a book
    @Test
    void RESP_24_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Borrower starts with no borrowed books -> No cannot return book -> Return false
        assertFalse(librarySystem.canReturnBook(borrower));
    }

    //RESP_24_test_2() - Borrower with a borrowed book can continue with return
    @Test
    void RESP_24_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Get borrower and bookCopy details for the scenario
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Give the borrower one checked-out book
        borrower.addBorrowedBook(bookCopy);
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Borrower should be allowed to return a book as count is at least 1
        assertTrue(librarySystem.canReturnBook(borrower));
    }

    //RESP_25_test_1() - Successful return provides confirmation
    @Test
    void RESP_25_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Get the borrower and bookCopy info
        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Set up the book as currently borrowed
        borrower.addBorrowedBook(bookCopy);
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Process the return
        librarySystem.processReturn(borrower, bookCopy);

        //Store the confirmation message
        String confirmation = librarySystem.getReturnConfirmation(borrower, bookCopy);

        //Successful return should provide confirmation message
        assertEquals("Return successful", confirmation); //Will fail as message does not match
    }

    //RESP_25_test_2() - No completed return means no confirmation
    @Test
    void RESP_25_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookCopy bookCopy = librarySystem.getBookTitles().getFirst().getCopies().getFirst();

        //Set up the book as currently borrowed
        borrower.addBorrowedBook(bookCopy);
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Do not process the return
        String confirmation = librarySystem.getReturnConfirmation(borrower, bookCopy);

        //No return confirmation should be provided -> Sends null
        assertNull(confirmation); //Will fail as we have a temp message that returns
    }

    //RESP_26_test_1() - Entered book title that does not exist
    @Test
    void RESP_26_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Book information entered by librarian
        String title = "The Unhoneymooners";
        String author = "Christina Lauren";
        int copyNumber = 21;

        BookTitle foundBookTitle = librarySystem.findBookTitle(title);

        //This title is not currently in the library
        assertNull(foundBookTitle); //Will fail as a temp book info will be returned
    }

    //RESP_26_test_2() - Entered title is correctly found and exists in DB
    @Test
    void RESP_26_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle expectedBookTitle = librarySystem.getBookTitles().getFirst();

        //Use the title as if it was entered by the librarian
        String title = expectedBookTitle.getTitle();

        //Use the title to search for the matching bookTitle in librarySystem
        BookTitle foundBookTitle = librarySystem.findBookTitle(title);

        //The system should find the existing title and should match
        assertEquals(expectedBookTitle, foundBookTitle);
    }

    //RESP_26_test_3() - Existing title with active hold queue. So cannot add another cop
    @Test
    void RESP_26_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        Borrower borrower = librarySystem.getBorrowers().getFirst();
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Make the book unavailable so a hold can be placed
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Add our borrower to the queue
        bookTitle.placeHold(borrower);

        //Existing title with an active hold queue cannot receive another copy -> Return false
        assertFalse(librarySystem.canAddCopyToTitle(bookTitle));
    }

    //RESP_27_test_1() - New title is added to the library system
    @Test
    void RESP_27_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Get the size of the library -> Used to verify if size has grown
        int originalSize = librarySystem.getBookTitles().size();

        BookTitle newBookTitle = librarySystem.createNewBookTitle("The Unhoneymooners", "Christina Lauren", 22);

        //The library should now contain one additional book title
        assertEquals(originalSize + 1, librarySystem.getBookTitles().size());

        //The new title should be part of the library collection
        assertTrue(librarySystem.getBookTitles().contains(newBookTitle));
    }

    //RESP_27_test_2() - New title stores the entered title, author
    @Test
    void RESP_27_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle newBookTitle = librarySystem.createNewBookTitle("The Unhoneymooners", "Christina Lauren", 22);

        //Confirm the book information icluding title, author and number were stored correctly
        assertEquals("The Unhoneymooners", newBookTitle.getTitle());
        assertEquals("Christina Lauren", newBookTitle.getAuthor());
    }

    //RESP_27_test_3() - New title contains correct copy number and status is set to AVAILABLE
    @Test
    void RESP_27_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle newBookTitle = librarySystem.createNewBookTitle("The Unhoneymooners", "Christina Lauren", 22);
        BookCopy bookCopy = newBookTitle.getCopies().getFirst();

        //Confirm the entered copy number is stored
        assertEquals(22, bookCopy.getCopyNumber());

        //New copies must begin as Available
        assertEquals(BookStatus.AVAILABLE, bookCopy.getStatus());
    }

    //RESP_28_test_1() - New physical copy is added to existing title
    @Test
    void RESP_28_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //For given title get the number of copies that exist
        int originalCopyCount = bookTitle.getCopies().size();
        BookCopy newBookCopy = librarySystem.addCopyToExistingTitle(bookTitle, 22);

        //Existing title should now contain one additional copy
        assertEquals(originalCopyCount + 1, bookTitle.getCopies().size());

        //The new copy should belong to this title
        assertTrue(bookTitle.getCopies().contains(newBookCopy));
    }

    //RESP_28_test_2() - New copy stores entered copy number and status is AVAILABLE
    @Test
    void RESP_28_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        BookCopy newBookCopy = librarySystem.addCopyToExistingTitle(bookTitle, 22);

        //New copy should use the entered copy number
        assertEquals(22, newBookCopy.getCopyNumber());

        //A newly added copy must start as Available
        assertEquals(BookStatus.AVAILABLE, newBookCopy.getStatus());
    }

    //RESP_28_test_3() - Duplicate copy number cannot be used
    @Test
    void RESP_28_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Copy number 1 already exists in the initialized library
        assertTrue(librarySystem.isCopyNumberUnique(22)); //Unqiue

        assertFalse(librarySystem.isCopyNumberUnique(1)); //Not unique
    }

    //RESP_29_test_1() - Successful book addition provides confirmation
    @Test
    void RESP_29_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab existing title and add a new copy for that book
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy newBookCopy = librarySystem.addCopyToExistingTitle(bookTitle, 22);

        //Store the conformation message once book has been added
        String confirmation = librarySystem.getAddBookConfirmation(newBookCopy);

        //Make sure the confirmation message matches the successful message
        assertEquals("Book copy added successfully", confirmation);
    }

    //RESP_29_test_2() - No added book means no confirmation
    @Test
    void RESP_29_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Nothing to add
        BookCopy newBookCopy = null;

        //When invalid add to library -> No confirmation should be sent out
        String confirmation = librarySystem.getAddBookConfirmation(newBookCopy);

        //Check if null
        assertNull(confirmation);
    }

    //RESP_30_test_1() - System provides all book titles for removal
    @Test
    void RESP_30_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Call getter and store all book titles for removal
        ArrayList<BookTitle> removalBookTitles = librarySystem.getBookTitlesForRemoval();

        //The removal list should contain all titles in the library
        assertEquals(librarySystem.getBookTitles().size(), removalBookTitles.size());

        //Confirm every title is included. Loop through each book title and make sure it is within removalBookTitles array
        for (BookTitle bookTitle : librarySystem.getBookTitles()) {
            assertTrue(removalBookTitles.contains(bookTitle));
        }
    }

    //RESP_30_test_2() - Librarian can access all physical copies for a title
    @Test
    void RESP_30_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab the first book for this scenario
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();

        //Add another physical copy to this existing title
        BookCopy secondCopy = librarySystem.addCopyToExistingTitle(bookTitle, 22);

        //Get a list of all titles that need to be removed
        ArrayList<BookTitle> removalBookTitles = librarySystem.getBookTitlesForRemoval();

        //Find the title in the removal list
        assertTrue(removalBookTitles.contains(bookTitle));

        //The title should contain both physical copies
        //Verify size
        assertEquals(2, bookTitle.getCopies().size());
        //Verify the copy is the same one that was added
        assertTrue(bookTitle.getCopies().contains(secondCopy));
    }

    //RESP_31_test_1() - AVAILABLE copy with no hold queue can be removed
    @Test
    void RESP_31_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab book and bookCopy info
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Book already starts as Available and there is no hold queue when intiialized -> Check if it can be removed
        assertTrue(librarySystem.canRemoveBookCopy(bookTitle, bookCopy));
    }

    //RESP_31_test_2() - Checked out copy cannot be removed
    @Test
    void RESP_31_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab book and bookCopy info
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Make the copy checked out -> Should not be allowed to remove
        bookCopy.setStatus(BookStatus.CHECKED_OUT);

        //Checked out copies cannot be removed -> Return false as cannot be removed
        assertFalse(librarySystem.canRemoveBookCopy(bookTitle, bookCopy));
    }

    //RESP_31_test_3() - Copy cannot be removed when title has an active hold queue
    @Test
    void RESP_31_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab book and bookCopy info
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Have a borrower this time to be in queue
        Borrower borrower = librarySystem.getBorrowers().getFirst();

        //Temporarily make the title unavailable so a hold can be placed by borrower
        bookCopy.setStatus(BookStatus.CHECKED_OUT);
        bookTitle.placeHold(borrower);

        //Make the physical copy Available again
        bookCopy.setStatus(BookStatus.AVAILABLE);

        //Even though the copy is Available,
        //the active hold queue prevents removal
        assertFalse(librarySystem.canRemoveBookCopy(bookTitle, bookCopy));
    }

    //RESP_32_test_1() - Removing one of multiple copies keeps the title
    @Test
    void RESP_32_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab a book title
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        //Add another copy for that bookTitle
        BookCopy secondCopy = librarySystem.addCopyToExistingTitle(bookTitle, 22);

        //Grab size of all bookTitles
        int originalTitleCount = librarySystem.getBookTitles().size();

        //Remove the newly added copy
        librarySystem.removeBookCopy(bookTitle, secondCopy);

        //The selected copy should be removed -> Should not exist
        assertFalse(bookTitle.getCopies().contains(secondCopy));

        //One copy should still remain
        assertEquals(1, bookTitle.getCopies().size());

        //The BookTitle itself should still exist. Only removed a copy (Extra check)
        assertTrue(librarySystem.getBookTitles().contains(bookTitle));

        //The number of titles should not change. Only removed a copy (Extra check)
        assertEquals(originalTitleCount, librarySystem.getBookTitles().size());
    }

    //RESP_32_test_2() - Removing the last copy also removes the BookTitle
    @Test
    void RESP_32_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab the book title and the copy associated. Initially should be only 1
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy onlyCopy = bookTitle.getCopies().getFirst();

        //Grab size of title as nothing new was added. Each book title has 1 copy
        int originalTitleCount = librarySystem.getBookTitles().size();

        //Remove the only physical copy of this title
        librarySystem.removeBookCopy(bookTitle, onlyCopy);

        //The physical copy should be removed
        assertEquals(0, bookTitle.getCopies().size());

        //Since no copies remain, the title should also be removed from library list
        assertFalse(librarySystem.getBookTitles().contains(bookTitle));

        //The library should now have one fewer title
        assertEquals(originalTitleCount - 1, librarySystem.getBookTitles().size());
    }

    //RESP_33_test_1() - Successful removal provides confirmation
    @Test
    void RESP_33_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Grab book title and book copy info
        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Remove the selected copy
        librarySystem.removeBookCopy(bookTitle, bookCopy);

        //Store the confirmation message -> Should be successful
        String confirmation = librarySystem.getRemovalConfirmation(bookTitle, bookCopy);

        assertEquals("Removal successful", confirmation); //Will fail as temp message in place
    }

    //RESP_33_test_2() - Removal not successful so means no confirmation
    @Test
    void RESP_33_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        BookTitle bookTitle = librarySystem.getBookTitles().getFirst();
        BookCopy bookCopy = bookTitle.getCopies().getFirst();

        //Get confirmation message -> As we have not called the removeBookCopy function, the confirmation should be null
        String confirmation = librarySystem.getRemovalConfirmation(bookTitle, bookCopy);

        assertNull(confirmation); //Will fail as temp message being sent out
    }

    //RESP_34_test_1() - Logged-in user is cleared after logout
    @Test
    void RESP_34_test_1() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Use the login function and pass valid credentials
        librarySystem.login("Samir", "sam.123");

        //Confirm the borrower was initially logged in first
        assertNotNull(librarySystem.getCurrentUser());

        //Log out
        librarySystem.logout();

        //Current user should be cleared. No user for session
        assertNull(librarySystem.getCurrentUser());
    }

    //RESP_34_test_2() - System has no authenticated user after logout
    @Test
    void RESP_34_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Pass in valid librarian credentials for testing
        librarySystem.login("Ruth", "keep!quiet");

        //Log out
        librarySystem.logout();

        //No user should remain authenticated
        assertFalse(librarySystem.getCurrentUser() != null);
    }

}