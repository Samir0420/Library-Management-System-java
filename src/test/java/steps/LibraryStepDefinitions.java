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
import org.example.BorrowTransaction;

import static org.junit.jupiter.api.Assertions.*;

public class LibraryStepDefinitions {

    //The library System for the current scenario
    private LibrarySystem librarySystem;

    //Add to see if last book return was complete
    private boolean lastReturnSucceeded;

    //Store the message of the return attempt
    private String lastReturnMessage;

    //Given: Initialize the new library system
    @Given("a new library system")
    public void newLibrarySystem() {
        librarySystem = new LibrarySystem();

        //Initialize as per R3.2
        lastReturnSucceeded = false;
        lastReturnMessage = null;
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

    //Given: Given borrower is logged in
    @Given("{string} is logged in")
    public void borrowerIsLoggedIn(String username) {
        //Get borrower details. Attempt to log in
        Borrower borrower = findBorrower(username);
        librarySystem.login(borrower.getUsername(), borrower.getPassword());

        //Validate the borrower matches
        assertSame(borrower, librarySystem.getCurrentUser());
    }

    //Given: Checking if specific title is available to the borrower
    @Given("{string} is available to {string}")
    public void titleIsAvailable(String title, String username) {
        //Get borrower and bookTitle details
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);

        //Make sure the book title exists
        assertNotNull(bookTitle);

        //Make sure the book title is available
        assertEquals("Available", bookTitle.getAvailabilityForBorrower(borrower));
    }

    //When: Check when borrower attempts to borrow the book title
    //This function will make sure it works for both successful and unsuccessful attempts as future rules will handle rejecting attempts of borrowing book (Reuse cose)
    @When("{string} borrows {string}")
    public void borrowerBorrowsTitle(String username, String title) {
        //Get borrower and bookTitle details. Make sure they exist and match
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);

        assertNotNull(bookTitle);
        assertSame(borrower, librarySystem.getCurrentUser());

        //Follow borrowing process like how it was done in A1
        if (!bookTitle.getAvailabilityForBorrower(borrower).equals("Available")) {          //If book not available
            return;
        }

        if (!librarySystem.canBorrowSelectedBook(borrower)) {                               //If borrower cannot borrow the title
            return;
        }

        BookCopy availableCopy = bookTitle.getAvailableCopy();                             //Get an available copy of the book and make sure it is not null
        if (availableCopy == null) {
            return;
        }

        //If the borrowing checks pass then proceed with calling functions that process a successful borrow
        //Select title -> Record borrow -> Update book status -> Remove borrower from queue (As they now borrow)
        librarySystem.selectBookTitle(bookTitle);
        librarySystem.recordBorrowTransaction(borrower, availableCopy);
        librarySystem.updateBorrowStatusAfterTransaction(borrower, availableCopy);
        librarySystem.removeBorrowerFromHoldQueue(borrower, bookTitle);
    }

    //Then: Verify the count of books borrowed by the borrower
    @Then("{string} should have {int} title borrowed")
    public void borrowerBorrowedCount(String username, int expectedCount) {
        //Get borrower and call getter check their borrower book count. Verify with expected value
        Borrower borrower = findBorrower(username);
        assertEquals(expectedCount, borrower.getBorrowedBookCount());
    }

    //Then: Validate of book checked out by the right user
    @Then("{string} should be checked out by {string}")
    public void titleShouldBeCheckedOut(String title, String username) {
        //Get borrower and book title details like before
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Keep a flag for when correct bookTitle/copy is found
        boolean found = false;

        //Go through every copy of the given bookTitle
        for (BookCopy copy : bookTitle.getCopies()) {

            //Check if borrower has the copy and status is checked out
            if (borrower.getBorrowedBooks().contains(copy) && copy.getStatus() == BookStatus.CHECKED_OUT) {
                //Update flag
                found = true;
                break;
            }
        }
        //Assert and verify if book has been checked out and borrowed by the right user
        assertTrue(found);
    }

    //Then: Reuse same function to make sure that the other title previously borrowed is still borrowed
    @Then("{string} should remain borrowed by {string}")
    public void titleShouldRemainBorrowed(String title, String username) {
        //Give the title and username. Check if that title is still borrowed by the user. For This testing we want to make sure the first book is still borrowed
        titleShouldBeCheckedOut(title, username);
    }

    //Then: Verify that the borrower has borrowed the book and transaction of this has been recorded
    @Then("a borrowing transaction should be recorded for {string} and {string}")
    public void transactionShouldBeRecorded(String username, String title) {
        //Get borrower and book title details like before
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Flag to verify is transaction recorded
        boolean transactionFound = false;

        //Go through all brrowing transactions in the library
        for (BorrowTransaction transaction : librarySystem.getBorrowTransactions()) {
            //Check if transaction matches with borrower and the copy for given book title has that specific transaction. Works as A1 has all this info already captured
            if (transaction.getBorrower() == borrower && bookTitle.getCopies().contains(transaction.getBookCopy())) {
                //Update flag if recorded
                transactionFound = true;
                break;
            }
        }

        //Validate
        assertTrue(transactionFound);
    }

    //Then: Just like when we verify if book is checked out (R2.1), check if now the book is available
    @Then("{string} should remain available")
    public void titleShouldRemainAvailable(String title) {
        //Get book title details and make sure it exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Get an available copy and make sure it is not null
        BookCopy availableCopy = bookTitle.getAvailableCopy();
        assertNotNull(availableCopy);

        //Make sure the status Available matches with what the current status is of the copy
        assertEquals(BookStatus.AVAILABLE, availableCopy.getStatus());
    }

    @Then("no borrowing transaction should be recorded for {string} and {string}")
    public void noBorrowingTransactionShouldBeRecorded(String username, String title) {

        //Get borrower and book title details like before and make sure they exist
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Flag to verify if transaction existed or not (Similar to R2.1 but this time make sure we do not have transaction as limit exceeded. Thats why separate function)
        boolean transactionFound = false;

        //Go through all borrowing transaction in the library system
        for (BorrowTransaction transaction : librarySystem.getBorrowTransactions()) {

            //Get borrower and check if the copy contains a transaction (Should not!)
            if (transaction.getBorrower() == borrower && bookTitle.getCopies().contains(transaction.getBookCopy())) {
                //if true -> Means error as limit of max 3 exceeded
                transactionFound = true;
                break;
            }
        }
        //Check for flag to be false
        assertFalse(transactionFound);
    }

    //Then: Make sure that a borrower second in queue does not become ahead of the first person in queue
    @Then("{string} should remain first in the hold queue for {string}")
    public void borrowerShouldRemainFirstInHoldQueue(String username, String title) {
        //Get borrower details and book title details and make sure they exist and are valid like done before
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Verify there is at least one borrower waiting. Queue should not be empty
        assertFalse(bookTitle.getBookHoldingQueue().isEmpty());

        //Verify the first borrower is still the expected borrower
        assertSame(borrower, bookTitle.getBookHoldingQueue().getFirst());
    }

    //When: Attempt user to place hold
    @When("{string} places a hold on {string}")
    public void borrowerPlacesHold(String username, String title) {
        //Get borrower and book title details like before and make sure they exist
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);
        assertSame(borrower, librarySystem.getCurrentUser());

        //Use the placeHold function from A1 to attempt a hold on book
        bookTitle.placeHold(borrower);
    }

    //Then: Make sure user in queue if Unavailable
    @Then("{string} should be in the hold queue for {string}")
    public void borrowerInHoldQueue(String username, String title) {
        //Get borrower and book title details like before and make sure they exist
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Check the queue and see if Borrower name present
        assertTrue(bookTitle.getBookHoldingQueue().contains(borrower));
    }

    //Then: Opposite of func above. Book available so user not in hold queue
    @Then("{string} should not be in the hold queue for {string}")
    public void borrowerNotInHoldQueue(String username, String title) {
        //Get borrower and book title details like before and make sure they exist
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Borrower name should not be present in queue
        assertFalse(bookTitle.getBookHoldingQueue().contains(borrower));
    }

    //Then: Verify that right amount of borrowers are in queue
    @Then("{string} should have {int} borrower in its hold queue")
    public void bookTitleBorrowerCount(String title, int expectedCount) {
        //Grab book title details and make sure it exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Make sure queue count matches with what is expected
        assertEquals(expectedCount, bookTitle.getBookHoldingQueue().size());
    }

    //When: Represents the action of a user returning a book
    //For R3.2 we must modify this function to support the new variables added as it ties into the scenarios of R3.2
    @When("{string} returns {string}")
    public void borrowerReturnsTitle(String username, String title) {

        //Reset the result for this return attempt
        lastReturnSucceeded = false;
        lastReturnMessage = null;

        //Get borrower and book title details, validate them
        Borrower borrower = findBorrower(username);
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);
        assertSame(borrower, librarySystem.getCurrentUser());

        //Add this NEW process as part of returning a borrowed book
        //Store the return message by calling the newly added "getReturnEligibility" function within LibrarySystem
        lastReturnMessage = librarySystem.getReturnEligibilityMessage(borrower);

        if (lastReturnMessage != null) {
            return;
        }

        //Find the physical copy borrowed by this borrower
        BookCopy borrowedCopy = null;

        //Go through each copy of the given bookTitle
        for (BookCopy copy : bookTitle.getCopies()) {
            if (borrower.getBorrowedBooks().contains(copy)) {
                borrowedCopy = copy;
                break;
            }
        }

        //If null -> Means borrower does not possess a copy
        if (borrowedCopy == null) {
            return;
        }

        //All checks done -> Process the book return
        librarySystem.processReturn(borrower, borrowedCopy);

        //If queue has more people waiting -> Record notification for the next person in line
        if (!bookTitle.getBookHoldingQueue().isEmpty()) {
            librarySystem.recordHoldNotification(bookTitle);
        }

        //Obtain the actual confirmation from the system
        lastReturnMessage = librarySystem.getReturnConfirmation(borrower, borrowedCopy);

        //Match that the message is showing return complete
        lastReturnSucceeded = "Return successful".equals(lastReturnMessage);
    }


    //Then: When no titles borrowed by borrower -> Reject the return process
    //After modifying the above function from R3.1 we can complete the scenario for R3.2 because we not have a return message to assert against
    @Then("the return should be rejected because no titles are borrowed")
    public void returnRejectedBecauseNoTitlesAreBorrowed() {
        //Verify the return did not succeed
        assertFalse(lastReturnSucceeded);

        //Verify the actual rejection message
        assertEquals("You currently have no books to return.", lastReturnMessage);
    }

    //Then: Book should be available to mentioned user
    @Then("{string} should be available to {string}")
    public void titleShouldBeAvailableTo(String title, String username) {

        //Get borrower and bookTitle details. Make sure they are valid
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        Borrower borrower = findBorrower(username);
        assertNotNull(bookTitle);

        //Check if book shows Available. Call existing function from A1 to get the status
        assertEquals("Available", bookTitle.getAvailabilityForBorrower(borrower));
    }

    //Then: Opposite of the function above where the book is Unavailable to specified borrower
    @Then("{string} should be unavailable to {string}")
    public void titleShouldBeUnavailableTo(String title, String username) {

        BookTitle bookTitle = librarySystem.findBookTitle(title);
        Borrower borrower = findBorrower(username);

        assertNotNull(bookTitle);

        //Assert for Unavailable
        assertEquals("Unavailable", bookTitle.getAvailabilityForBorrower(borrower));
    }

    //Then: Verify if specified borrower has a notification
    @Then("{string} should have a recorded hold notification")
    public void borrowerShouldHaveRecordedHoldNotification(String username) {
        //Get borrower detail
        Borrower borrower = findBorrower(username);
        //Simply call existing function that calls a getter. Looks inside of array for name of Borrower
        assertTrue(librarySystem.getHoldNotifications().contains(borrower)
        );
    }

    //Given: Provide librarian name and verify if logged in
    @Given("{string} is logged in as a librarian")
    public void librarianIsLoggedIn(String username) {

        Librarian librarian = null;

        //Go through eaach existing librarian
        for (Librarian existingLibrarian : librarySystem.getLibrarians()) {
            //If librarian name passed exists in the system, update librarian variable to username
            if (existingLibrarian.getUsername().equals(username)) {
                librarian = existingLibrarian;
                break;
            }
        }

        //Make sure the librarian is not null
        assertNotNull(librarian);

        //Use librarian credentials and log in. Make sure it is the same librarian
        librarySystem.login(librarian.getUsername(), librarian.getPassword());
        assertSame(librarian, librarySystem.getCurrentUser());
    }

    //When: Verify action of librarian adding a book title with author and copy number
    @When("{string} adds {string} by {string} with copy number {int}")
    public void librarianAddsBook(String username, String title, String author, int copyNumber) {

        //Get username, verify exists, check if username is librarian
        User currentUser = librarySystem.getCurrentUser();
        assertNotNull(currentUser);
        assertTrue(currentUser instanceof Librarian);
        assertEquals(username, currentUser.getUsername());

        //Call existing function to check if copyNumber passed is unique
        if (!librarySystem.isCopyNumberUnique(copyNumber)) {
            return;
        }

        //Determine whether this is a new or existing title
        BookTitle existingTitle = librarySystem.findBookTitle(title);
        if (existingTitle == null) {
            //Create a completely new title passing in the details. Call function from A1
            librarySystem.createNewBookTitle(title, author, copyNumber);
        }

        else {
            //Existing title: only add a copy if the hold queue is empty
            if (!librarySystem.canAddCopyToTitle(existingTitle)) {
                return;
            }

            librarySystem.addCopyToExistingTitle(existingTitle, copyNumber);
        }
    }

    //Then: Verify that the book is in the library
    @Then("{string} should exist in the library")
    public void titleShouldExist(String title) {
        //Call existing function and make sure it is not null
        assertNotNull(librarySystem.findBookTitle(title));
    }

    //Then: Verify the number of copies for given book title
    @Then("{string} should have {int} physical copy/copies")
    public void titleShouldHaveCopies(String title, int expectedCount) {

        //Get bookTitle details and make sure it exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);
        //Verify the size of array for the copies of a given book title to the expected out
        assertEquals(expectedCount, bookTitle.getCopies().size());
    }

    //Then: Verify the newly added copy number for given book title. As it has just been added, it should be Available
    @Then("copy number {int} of {string} should be available")
    public void specificCopyShouldBeAvailable(int copyNumber, String title) {
        //Get bookTitle details and make sure it exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        BookCopy matchingCopy = null;

        //Go through each copy of a given title
        for (BookCopy copy : bookTitle.getCopies()) {
            //If copy number matches with passed in copyNumber
            if (copy.getCopyNumber() == copyNumber) {
                //Update the matchingCopy variable
                matchingCopy = copy;
                break;
            }
        }

        //make sure the copy is not null and the status is Available
        assertNotNull(matchingCopy);
        assertEquals(BookStatus.AVAILABLE, matchingCopy.getStatus());
    }

    //Then: Similar to the function available but this time we should not add the book under certain circumstances
    @Then("copy number {int} of {string} should not exist")
    public void copyShouldNotExist(int copyNumber, String title) {

        //Get the bookTitle details and make sure it exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Go through every copy of the bookTitle
        for (BookCopy copy : bookTitle.getCopies()) {

            //Fail if the rejected copy number was added. If equals means copyNumber was added (Not what we want)
            assertNotEquals(copyNumber, copy.getCopyNumber());
        }
    }

    //Given: Book having a second copy (As we are going to be removing books we will need our initial state to have more than one copy) (By default we only have one copy for each book as per A1)
    @Given("{string} has an additional copy numbered {int}")
    public void titleHasAdditionalCopy(String title, int copyNumber) {

        //Grab the book title details like before and make sure it is valid and exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Use an existing librarian account to establish the setup. Grab the first one here
        Librarian librarian = librarySystem.getLibrarians().getFirst();

        librarySystem.login(librarian.getUsername(), librarian.getPassword());
        assertSame(librarian, librarySystem.getCurrentUser());

        //Use the functions from A1 and call them to create a new copy for book
        //Validate unique copy -> Validate if copy can be added to booKTitle -> Store this new addedCopy -> Verify added copy exists and it is AVAILABLE when first added
        assertTrue(librarySystem.isCopyNumberUnique(copyNumber));
        assertTrue(librarySystem.canAddCopyToTitle(bookTitle));
        BookCopy addedCopy = librarySystem.addCopyToExistingTitle(bookTitle, copyNumber);
        assertNotNull(addedCopy);
        assertEquals(BookStatus.AVAILABLE, addedCopy.getStatus());

        //Log out
        librarySystem.logout();
    }

    //When: Given librarian removed the copy of given title (This is most important for this Use Case as it focuses on removing a book)
    @When("{string} removes copy number {int} of {string}")
    public void librarianRemovesCopy(String username, int copyNumber, String title) {
        //Grabt he currentUser -> Validate it is librarian -> Get details
        User currentUser = librarySystem.getCurrentUser();
        assertNotNull(currentUser);
        assertTrue(currentUser instanceof Librarian);
        assertEquals(username, currentUser.getUsername());

        //Grab the book title details and make sure it exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        BookCopy selectedCopy = null;

        //Go through every copy of given bookTitle -> Find the copy number that needs to be removed and store it
        for (BookCopy copy : bookTitle.getCopies()) {
            if (copy.getCopyNumber() == copyNumber) {
                selectedCopy = copy;
                break;
            }
        }

        //If null -> Means copy does not exist
        if (selectedCopy == null) {
            return;
        }

        //Call existing functions to check if bookCopy can be removed (Follow A1 steps)
        if (!librarySystem.canRemoveBookCopy(bookTitle, selectedCopy)) {
            return;
        }

        //Once verified -> Call func to remove bookCopy
        librarySystem.removeBookCopy(bookTitle, selectedCopy);
    }

    //Then: We need to create a function that will satisfy our assertion (Important function as there are situations when books cannot be removed and so the copy should still exist)
    @Then("copy number {int} of {string} should still exist")
    public void copyShouldStillExist(int copyNumber, String title) {

        //Get the book details and make sure it is valid and exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        boolean copyFound = false;

        //Go through each copy for a given bookTitle -> If copy is found -> Means it exists for that title
        for (BookCopy copy : bookTitle.getCopies()) {
            if (copy.getCopyNumber() == copyNumber) {
                copyFound = true;
                break;
            }
        }

        //Check if the copy exists by checking for "True"
        assertTrue(copyFound);
    }

    //Given: Copy number of given book is verified to see if removed
    @Given("copy number {int} of {string} has already been removed")
    public void copyHasAlreadyBeenRemoved(int copyNumber, String title) {

        //Get book title details and make sure it exists
        BookTitle bookTitle = librarySystem.findBookTitle(title);
        assertNotNull(bookTitle);

        //Get librarian details and make sure the librarian logged in is the same
        Librarian librarian = librarySystem.getLibrarians().getFirst();
        librarySystem.login(librarian.getUsername(), librarian.getPassword());
        assertSame(librarian, librarySystem.getCurrentUser());

        BookCopy selectedCopy = null;

        //Go through each copy of given book title until the copy you are looking for is found
        for (BookCopy copy : bookTitle.getCopies()) {
            if (copy.getCopyNumber() == copyNumber) {
                selectedCopy = copy;
                break;
            }
        }

        assertNotNull(selectedCopy);

        //Follow removal rules -> Check if book copy can be removed
        assertTrue(librarySystem.canRemoveBookCopy(bookTitle, selectedCopy));

        //Use A1 functions created to remove a book
        librarySystem.removeBookCopy(bookTitle, selectedCopy);

        //Verify the book copy no longer exists by checking for "False"
        assertFalse(bookTitle.getCopies().contains(selectedCopy));

        librarySystem.logout();
    }

    //Then: Verifies the book does not exist in library after having been removed
    @Then("{string} should no longer exist in the library")
    public void titleShouldNoLongerExist(String title) {
        //Call our existing function to search library for book -> Should give null as does not exist
        assertNull(librarySystem.findBookTitle(title));
    }

    //Then: Verify the borrower can no longer see teh title
    @Then("{string} should not appear in the borrower collection")
    public void titleShouldNotAppearInBorrowerCollection(String title) {

        boolean titleFound = false;

        //Go through each bookTitle and see if it matches with the name passed in
        for (BookTitle bookTitle : librarySystem.getBookTitles()) {
            if (bookTitle.getTitle().equals(title)) {
                titleFound = true;
                break;
            }
        }

        //By checking for "False" means that title was not found
        assertFalse(titleFound);
    }
}
