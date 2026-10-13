package org.example;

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
            BookCopy bookCopy = bookTitle.getCopies().get(0);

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
            BookCopy currentBookCopy = librarySystem.getBookTitles().get(i).getCopies().get(0);

            for (int j = i + 1; j < librarySystem.getBookTitles().size(); j++) {

                //Loop through each other book other that current book
                BookCopy otherBookCopy = librarySystem.getBookTitles().get(j).getCopies().get(0);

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

        //Confirm that currentUser is same as user passed (will fail as getter returns null)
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
        assertEquals(3, operations.size()); //Will fail as there is only 1 operation
        assertEquals("Borrow Book", operations.get(0)); //Will fail as we have a temporary operation
        assertEquals("Return Book", operations.get(1)); //Will fail as we don't have any operation in index 2
        assertEquals("Log Out", operations.get(3)); //Will fail as we don't have any operations in index 3
    }

    //RESP_05_test_2() - If user Librarian -> Provide librarian operations
    @Test
    void RESP_05_test_2() {
        LibrarySystem librarySystem = new LibrarySystem();

        //Pass in valid librarian credebtials
        librarySystem.login("Ruth", "keep!quiet");

        ArrayList<String> operations = librarySystem.getAvailableOperations();

        //Confirm librarian received correct operations
        assertEquals(3, operations.size()); //Will fail as there is only 1 operation
        assertEquals("Add Book", operations.get(0)); //Will fail as we have a temporary operation
        assertEquals("Remove Book", operations.get(1)); //Will fail as we don't have any operation in index 2
        assertEquals("Log Out", operations.get(3)); //Will fail as we don't have any operations in index 3
    }

    //RESP_05_test_3() - If no user logged in -> No operations provided
    @Test
    void RESP_05_test_3() {
        LibrarySystem librarySystem = new LibrarySystem();

        ArrayList<String> operations = librarySystem.getAvailableOperations();

        //No user is logged in, so no role operations should be available
        assertEquals(0, operations.size()); //Will fail as we have a test operation so size=1
    }

}