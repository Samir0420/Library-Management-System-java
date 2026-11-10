package steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import org.example.LibrarySystem;
import org.example.User;
import org.example.Borrower;
import org.example.Librarian;
import org.example.BookTitle;
import org.example.BookCopy;
import org.example.BookStatus;

import static org.junit.jupiter.api.Assertions.*;

public class LibraryStepDefinitions {

    //The library System for the current scenario
    private LibrarySystem librarySystem;

    //Given: Initialize the new library system
    @Given("a new library system")
    public void newLibrarySystem() {
        librarySystem = new LibrarySystem();
    }

    //When: Attempt to log in using the provided credentials
    @When("{string} logs in with the password {string}")
    public void logInWithPassword(String username, String password) {
        //Call the login function that was created in Assignment 1
        librarySystem.login(username, password);
    }

    //Then: Verify the username of the logged-in user (R1.1)
    @Then("the current user should be {string}")
    public void currentUserShouldBe(String expectedUsername) {
        //Get the user and make sure it first exists
        assertNotNull(librarySystem.getCurrentUser());

        //Then make sure that the user is the same user that logged-in
        assertEquals(expectedUsername, librarySystem.getCurrentUser().getUsername());
    }

    //Then: Verify that the user has the correct role (R1.1)
    @Then("the current user should have the role of a {string}")
    public void currentUserShouldHaveRole(String expectedRole) {
        //Grab the current user and make sure it exists
        User currentUser = librarySystem.getCurrentUser();
        assertNotNull(currentUser);

        //If user is Borrower -> Verify role
        if (expectedRole.equals("Borrower")) {
            assertTrue(currentUser instanceof Borrower);
        }
        //If user is Librarian -> Verify role
        else if (expectedRole.equals("Librarian")) {
            assertTrue(currentUser instanceof Librarian);
        }

        //Else the role was not what was expected -> Fail -> Display what this unknown role is
        else {
            fail("Unknown role: " + expectedRole);
        }
    }

    //Then: Verify that invalid credentials do not allow the user to log in
    @Then("do not allow the user to be logged in")
    public void denyUserLogin() {

        //invalid password or username means user does not exist -> Verify null
        assertNull(librarySystem.getCurrentUser());
    }

    private Borrower findBorrower(String username) {
        //Go through each borrower in the library system
        for (Borrower borrower : librarySystem.getBorrowers()) {
            //Verify ig borrower username matches
            if (borrower.getUsername().equals(username)) {
                return borrower;
            }
        }
        //Throw a message saying Unknown borrower followed by the name (Good way for error handling)
        throw new IllegalArgumentException("Unknown borrower: " + username);
    }

    //Given: Make the given valid borrower borrow the book specified (R1.3)
    @Given("{string} has borrowed {string}")
    public void borrowerHasBorrowed(String username, String title) {

        //Find/verify borrower
        Borrower borrower = findBorrower(username);

        //Grab book title and make sure it exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Log into the library system using the borrower username and password (Make sure valid
        librarySystem.login(borrower.getUsername(), borrower.getPassword());
        assertSame(borrower, librarySystem.getCurrentUser());

        //Check if book title is valid and is available
        assertEquals("Available", bookTitle.getAvailabilityForBorrower(borrower));
        assertTrue(librarySystem.canBorrowSelectedBook(borrower));

        //Get an available copy for book title (verify copy exists)
        librarySystem.selectBookTitle(bookTitle);
        BookCopy copy = bookTitle.getAvailableCopy();
        assertNotNull(copy);

        //Allow the borrower to borrow book, record the transaction, update the queue
        librarySystem.recordBorrowTransaction(borrower, copy);
        librarySystem.updateBorrowStatusAfterTransaction(borrower, copy);
        librarySystem.removeBorrowerFromHoldQueue(borrower, bookTitle);

        assertEquals(BookStatus.CHECKED_OUT, copy.getStatus());

        librarySystem.logout();
    }

    //Grab username and the book the user wants to borrow and place them on hold
    //This function will do all tackking for queue position and will simpyl be called for R1.3
    private void placeBorrowerOnHold(String username, String title, int position) {
        //Find borrower and bookTitle details
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Log in as the borrower
        librarySystem.login(borrower.getUsername(), borrower.getPassword());
        assertSame(borrower, librarySystem.getCurrentUser());

        //Make sure the book is Unavailable as we are testing the queue
        assertEquals("Unavailable", bookTitle.getAvailabilityForBorrower(borrower));
        assertTrue(bookTitle.canPlaceHold(borrower));

        //Add the borrower to the queue. This will allow us to keep track of position now and verify first, second, etc borrower position
        bookTitle.placeHold(borrower);
        assertEquals(position, bookTitle.getBookHoldingQueue().size());
        assertSame(borrower, bookTitle.getBookHoldingQueue().get(position - 1));

        librarySystem.logout();
    }

    //Given: Check if provided user is first in the queue
    @Given("{string} is first in the hold queue for {string}")
    public void borrowerIsFirstInQueue(String username, String title) {
        placeBorrowerOnHold(username, title, 1);
    }

    //Given: Check if provided user is second in the queue
    @Given("{string} is second in the hold queue for {string}")
    public void borrowerIsSecondInQueue(String username, String title) {
        placeBorrowerOnHold(username, title, 2);
    }

    //Given: Take a valid user and return a book through the standard process defined
    @Given("{string} has returned {string}")
    public void borrowerHasReturned(String username, String title) {

        //Grab borrower and bookTitle details
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Log in to the library system. Verify book can be returned
        librarySystem.login(borrower.getUsername(), borrower.getPassword());
        assertSame(borrower, librarySystem.getCurrentUser());
        assertTrue(librarySystem.canReturnBook(borrower));

        BookCopy borrowedCopy = null;

        //Go through each copy for given bookTitle
        for (BookCopy copy : bookTitle.getCopies()) {
            //Check if the current borrower has an existing copy that is borrowed
            if (borrower.getBorrowedBooks().contains(copy)) {
                borrowedCopy = copy;
                break;
            }
        }

        //Verify copy has been borrowed
        assertNotNull(borrowedCopy);

        //Use the existing return operation from Assignment 1
        librarySystem.processReturn(borrower, borrowedCopy);

        //Record the notification for the next eligible borrower
        if (!bookTitle.getBookHoldingQueue().isEmpty()) {
            librarySystem.recordHoldNotification(bookTitle);
        }

        //Verify the book is now available after being returned
        assertEquals(BookStatus.AVAILABLE, borrowedCopy.getStatus());
        //Verify the book copy is no longer borrowed by borrower
        assertFalse(borrower.getBorrowedBooks().contains(borrowedCopy));

        librarySystem.logout();
    }

    //Then: Verify that the notification was received for user first in queue
    @Then("{string} should receive an available hold notification")
    public void borrowerShouldReceiveNotification(String username) {

        //Make sure user logged in, verify the user, make sure the notification is the same match
        assertNotNull(librarySystem.getCurrentUser());
        assertEquals(username, librarySystem.getCurrentUser().getUsername());
        assertEquals("Held book is available", librarySystem.getLastLoginHoldNotification());
    }

    //Then: Verify that the notification was not sent to user who is second in queue
    @Then("{string} should not receive an available hold notification")
    public void borrowerShouldNotReceiveNotification(String username) {
        //Make sure user logged in, verify the user
        assertNotNull(librarySystem.getCurrentUser());
        assertEquals(username, librarySystem.getCurrentUser().getUsername());
        //This time make sure that no notification was sent out (hence null)
        assertNull(librarySystem.getLastLoginHoldNotification());
    }





}
