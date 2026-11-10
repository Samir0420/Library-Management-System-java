package org.example;

import com.sun.jdi.BooleanValue;

import java.awt.print.Book;
import java.util.ArrayList;

public class LibrarySystem {

    private ArrayList<BookTitle> bookTitles;
    private ArrayList<Borrower> borrowers;
    private ArrayList<Librarian> librarians;
    private User currentUser;
    private BookTitle selectedBookTitle;
    private ArrayList<BorrowTransaction> borrowTransactions;
    private ArrayList<Borrower> holdNotification;

    private String lastLoginHoldNotification;           //Used by A2 (Fixing some logic for login function so Cucumber can work properly)

    public LibrarySystem() {
        //Create new array with all book titles (Initialize 20 unique books at the start)
        bookTitles = new ArrayList<BookTitle>();

        //Create new array to keep track of all librarians and borrowers
        borrowers = new ArrayList<Borrower>();
        librarians = new ArrayList<Librarian>();

        //Initialize the array recording our transaction for borrowing books
        borrowTransactions = new ArrayList<BorrowTransaction>();

        //Initialize a list of borrowers who should receive a notification that a borrowed book is now available
        holdNotification = new ArrayList<Borrower>();

        //Initialize 5 borrowers and give them a unique name and password
        borrowers.add(new Borrower("Samir", "sam.123"));
        borrowers.add(new Borrower("Ben", "booklover23"));
        borrowers.add(new Borrower("Tim", "i_liketoRead47"));
        borrowers.add(new Borrower("Pam", "hardcoverLover"));
        borrowers.add(new Borrower("Mort", "ineedsome@coffee"));

        //Initialize 2 librarians and give them unique name and password
        librarians.add(new Librarian("Ruth", "keep!quiet"));
        librarians.add(new Librarian("Rachael", "bestLibrarianEver_"));


        //As we want 20 unique books the copy number at the start will all be different
        //RESP_01_test_4() checks that each copy number is unique. To satisfy this make sure each number is different
        bookTitles.add(new BookTitle("A Game of Thrones (A Song of Ice and Fire, #1)", "George R.R. Martin", 1));
        bookTitles.add(new BookTitle("The Secret History", "Donna Tartt", 2));
        bookTitles.add(new BookTitle("The Picture of Dorian Gray", "Oscar Wilde", 3));
        bookTitles.add(new BookTitle("1984", "George Orwell", 4));
        bookTitles.add(new BookTitle("Dungeon Crawler Carl", "Matt Dinniman", 5));
        bookTitles.add(new BookTitle("Piranesi", "Susanna Clarke", 6));
        bookTitles.add(new BookTitle("Project Hail Mary", "Andy Weir", 7));
        bookTitles.add(new BookTitle("The Seven Year Slip", "Ashley Poston", 8));
        bookTitles.add(new BookTitle("Red Rising (Red Rising Saga, #1", "Pierce Brown", 9));
        bookTitles.add(new BookTitle("The Great Gatsby", "F. Scott Fitzgerald", 10));
        bookTitles.add(new BookTitle("Funny Story", "Emily Henry", 11));
        bookTitles.add(new BookTitle("The Silent Patient", "Alex Michaelides", 12));
        bookTitles.add(new BookTitle("Gone Girl", "Gillian Flynn", 13));
        bookTitles.add(new BookTitle("And Then There Were None", "Agatha Christie", 14));
        bookTitles.add(new BookTitle("Recursion", "Blake Crouch", 15));
        bookTitles.add(new BookTitle("The Hobbit", "J. R. R. Tolkien", 16));
        bookTitles.add(new BookTitle("11/22/63", "Stephen King", 17));
        bookTitles.add(new BookTitle("Verity", "Colleen Hoover", 18));
        bookTitles.add(new BookTitle("Frankenstein", "Mary Shelly", 19));
        bookTitles.add(new BookTitle("The Brothers Karamazov", "Fyodor Dostoevsky", 20));
    }

    //Create an authenticateUser function that will authenticate a user when passed in a username and password
    public User authenticateUser(String username, String password) {
        //Go through every borrower account
        for (Borrower borrower : borrowers) {
            //Make sure username and password passed in equal the same when using getter functions
            if (borrower.getUsername().equals(username) && borrower.getPassword().equals(password)) {
                return borrower;
            }
        }
        //Go through every librarian account
        for (Librarian librarian : librarians) {
            //Make sure username and password passed in equal the same when using getter functions
            if (librarian.getUsername().equals(username) && librarian.getPassword().equals(password)) {
                return librarian;
            }
        }

        //Else no username and password found so return null
        return null;
    }

    //Create a function that will log in the user to new session as currentUser
    public void login(String username, String password) {

        //Reset the notification for each new login attempt (Adding as part of A2) (Allows us to make sure second borrower in queue does not receive a notification
        lastLoginHoldNotification = null;

        //Create a user that will be checked for valid credentials
        User validUser = authenticateUser(username, password);

        //If authentication is successful (exists as borrower or librarian), set the user as currentUser
        if(validUser != null) {
            currentUser = validUser;

            //Check if borrower -> If yes -> Store the notification for that borrower during login phase (Required for A2 - R1.3 for UC01_UserLogin)
            if(validUser instanceof Borrower) {
                lastLoginHoldNotification = getHoldInfo((Borrower) validUser);
            }
        }

    }

    //Create a function that will log out the user
    public void logout() {
        currentUser = null;
    }

    //This function will allow the passed in book title to be selected by the borrower
    public void selectBookTitle(BookTitle bookTitle) {
        //Store the book title selected by the borrower
        selectedBookTitle = bookTitle;
    }

    //Create a function to record a transaction when passed in borrower chooses a specific bookCopy
    public void recordBorrowTransaction(Borrower borrower, BookCopy bookCopy) {
        //Create a borrowing transaction with the borrower and book copy
        BorrowTransaction transaction = new BorrowTransaction(borrower, bookCopy);

        //Store the transaction in the array
        borrowTransactions.add(transaction);
    }

    //Create a function that takes records the notification for book holds when a book title has been passed in
    public void recordHoldNotification(BookTitle bookTitle) {
        //Find the first borrower waiting for this available title
        Borrower borrower = getNextBorrowerForAvailableBook(bookTitle);

        //Only record a notification if a borrower is actually waiting
        if (borrower != null) {
            holdNotification.add(borrower);
        }
    }

    public void updateBorrowStatusAfterTransaction(Borrower borrower, BookCopy bookCopy) {
        //Add the bookCopy to the borrowers account
        borrower.addBorrowedBook(bookCopy);

        //Change the book status to CHECKED_OUT as it has now been borrowed by borrower
        bookCopy.setStatus(BookStatus.CHECKED_OUT);
    }

    public void removeBorrowerFromHoldQueue(Borrower borrower, BookTitle bookTitle) {
        //Remove the borrower from the book title's hold queue
        bookTitle.getBookHoldingQueue().remove(borrower);
    }

    //Create a function that takes in a borrower and sees if they are eligible to borrow the book or not
    public boolean canBorrowSelectedBook(Borrower borrower) {
        //Use the borrower's existing borrowing-limit check implemented previously
        return borrower.canBorrowBook();
    }

    //Create a function to check if a borrower can return a book (Edge case: No books to return)
    public boolean canReturnBook(Borrower borrower) {
        //If borrower has at least 1 book borrowed -> Return true -> Allowed to return
        return borrower.getBorrowedBookCount() > 0;
    }

    //Add this function. This will not change the logic behind borrowing
    //Previously the message was displayed in Main.java. We want this message to be accessible through a feature file
    //That is why we create a new function to return this message. Will be used for R3.2 in A2
    public String getReturnEligibilityMessage(Borrower borrower) {

        //Check whether the borrower has any titles to return
        if (!canReturnBook(borrower)) {
            return "You currently have no books to return.";
        }

        //No eligibility error
        return null;
    }

    //Create a function to check if librarian can remove a book
    public boolean canRemoveBookCopy(BookTitle bookTitle, BookCopy bookCopy) {
        //The copy must be Available
        boolean bookIsAvailable = bookCopy.getStatus() == BookStatus.AVAILABLE;

        //The title must not have any borrowers waiting on hold
        boolean noActiveHolds = bookTitle.getBookHoldingQueue().isEmpty();

        //Both conditions must be true for the copy to be removed
        return bookIsAvailable && noActiveHolds;
    }

    //Create a function that removed the bookCopy after confirming if it can be removed
    public void removeBookCopy(BookTitle bookTitle, BookCopy bookCopy) {
        //Remove the selected physical copy from the title
        bookTitle.getCopies().remove(bookCopy);

        //If there are no copies left, remove the entire title from bookTitles array
        if (bookTitle.getCopies().isEmpty()) {
            bookTitles.remove(bookTitle);
        }
    }

    public void processReturn(Borrower borrower, BookCopy bookCopy) {
        //Remove the returned book from the borrower's borrowed books
        borrower.getBorrowedBooks().remove(bookCopy);

        //Change the physical book copy back to available
        bookCopy.setStatus(BookStatus.AVAILABLE);
    }

    //Provide a title and return the book with its title, author and copyNumber
    public BookTitle findBookTitle(String title) {

        //Look through all book titles in the library
        for (BookTitle bookTitle : bookTitles) {

            //If the title matches, return the existing BookTitle
            if (bookTitle.getTitle().equals(title)) {
                return bookTitle;
            }
        }

        //No matching title was found
        return null;
    }

    //Create a function that checks if a copy can be added to a bookTitle
    public boolean canAddCopyToTitle(BookTitle bookTitle) {

        //A new copy can only be added if there is no active hold queue. Check if holding queue is empty for booktitle
        return bookTitle.getBookHoldingQueue().isEmpty();
    }

    //Create a function that will take in title, author, and copy number and create a book title in library system
    public BookTitle createNewBookTitle(String title, String author, int copyNumber) {

            //Create the new book title with the given information
            BookTitle newBookTitle = new BookTitle(title, author, copyNumber);

            //Add the new title to the library collection
            bookTitles.add(newBookTitle);

            //Return the newly created title
            return newBookTitle;

    }

    //Create a function that adds a new copy of an existing book from the library system
    public BookCopy addCopyToExistingTitle(BookTitle bookTitle, int copyNumber) {
        //Do not add the copy if the number is already being used
        if (!isCopyNumberUnique(copyNumber)) {
            return null;
        }

        //Create the new physical copy
        BookCopy newBookCopy = new BookCopy(copyNumber);

        //Add the copy to the existing title
        bookTitle.getCopies().add(newBookCopy);

        //Return the newly added copy
        return newBookCopy;

    }

    //Check if the copyNumber provided already exists or not
    public boolean isCopyNumberUnique(int copyNumber) {
        //Check every title in the library
        for (BookTitle bookTitle : bookTitles) {

            //Check every physical copy under that title
            for (BookCopy bookCopy : bookTitle.getCopies()) {

                //If this copy number already exists, it is not unique
                if (bookCopy.getCopyNumber() == copyNumber) {
                    return false;
                }
            }
        }

        //No matching copy number was found
        return true;
    }

    //Create a getter to get transactions array for all borrowed books
    public ArrayList<BorrowTransaction> getBorrowTransactions() {
        return borrowTransactions;
    }

    //Create a getter to return the list of all book titles in collection
    public ArrayList<BookTitle> getBookTitles(){
        return bookTitles;
    }

    //Create a getter to get all people that have borrowed a book (They will be added to the Borrower list)
    public ArrayList<Borrower> getBorrowers() {
        return borrowers;
    }

    //Create a getter to get all people who are librarians (Can have more than 1 librarian)
    public ArrayList<Librarian> getLibrarians() {
        return librarians;
    }

    //Create a getter that will return the notification that needs to be send out for books on hold
    public ArrayList<Borrower> getHoldNotifications() {
        return holdNotification;
    }

    //Create a getter to get the current user in the login session
    public User getCurrentUser() {
        return currentUser;
    }

    //Create a getter to get the information of book title
    public BookTitle getSelectedBookTitle() {
        return selectedBookTitle;
    }

    //Create a getter that takes in the borrower and provides the list
    public ArrayList<BookCopy> getBorrowedBooksFor(Borrower borrower) {
        //Return all books currently borrowed by this borrower
        return borrower.getBorrowedBooks();
    }

    //Create a getter that returns the next available Borrower once the book has been returnined
    public Borrower getNextBorrowerForAvailableBook(BookTitle bookTitle) {
        //Check if there is an available physical copy
        boolean availableCopyFound = false;

        //Loop through every copy of the title passed in
        for (BookCopy bookCopy : bookTitle.getCopies()) {
            //if an available copy is found break out of loop -> Find the first borrower waiting in queue for that bookTitle and return credentials
            if (bookCopy.getStatus() == BookStatus.AVAILABLE) {
                availableCopyFound = true;
                break;
            }
        }

        //If no copy is available, no borrower should receive it yet
        if (!availableCopyFound) {
            return null;
        }

        //If nobody is waiting on hold, there is no next borrower so return null
        if (bookTitle.getBookHoldingQueue().isEmpty()) {
            return null;
        }

        //Return the borrower at the front of the hold queue
        return bookTitle.getBookHoldingQueue().getFirst();
    }

    public String getBorrowingConfirmation(Borrower borrower, BookCopy bookCopy) {
        //Check that the borrower has this book copy
        boolean borrowerHasBook = borrower.getBorrowedBooks().contains(bookCopy);

        //Check that the physical copy is checked out
        boolean bookIsCheckedOut = bookCopy.getStatus() == BookStatus.CHECKED_OUT;

        //Only provide confirmation if both conditions are true
        if (borrowerHasBook && bookIsCheckedOut) {
            return "Borrowing successful";
        }

        //Borrowing transaction was not completed
        return "Error borrowing book";
    }

    //Create a getter that displays a successful message for when a borrowed book has been returned
    public String getReturnConfirmation(Borrower borrower, BookCopy bookCopy) {
        //Check if the borrower no longer has this book
        boolean borrowerStillHasBook = borrower.getBorrowedBooks().contains(bookCopy);

        //Check if the returned copy is available again
        boolean bookIsAvailable = bookCopy.getStatus() == BookStatus.AVAILABLE;

        //Return confirmation only if the return was completed
        if (!borrowerStillHasBook && bookIsAvailable) {
            return "Return successful";
        }

        return null;
    }

    //Create a getter that displays a successful message for when a book copy has been added
    public String getAddBookConfirmation(BookCopy bookCopy) {
        //If a book copy was successfully created and added
        if (bookCopy != null) {
            return "Book copy added successfully";
        }

        //No book copy was added
        return null;
    }

    //Create a getter that displays a successful message for when a book copy has been removed
    public String getRemovalConfirmation(BookTitle bookTitle, BookCopy bookCopy) {

        //Check whether the selected copy is no longer part of the title
        boolean copyWasRemoved = !bookTitle.getCopies().contains(bookCopy);

        //Only provide confirmation after a successful removal
        if (copyWasRemoved) {
            return "Removal successful";
        }

        return null;
    }

    //Create a getter that will return all the book titles available so librarian can select what to remove
    public ArrayList<BookTitle> getBookTitlesForRemoval() {

        //Return the array of all book titles. Already existing
        return bookTitles;
    }


    //Create a getter that will take in a borrower and return the borrowing details
    public String getBorrowingDetails(Borrower borrower) {

        //If no book was selected, meaning no details to provide
        if(selectedBookTitle == null) {
            return null;
        }

        //Get the availability of the selected title for the passed in borrower
        String availability = selectedBookTitle.getAvailabilityForBorrower(borrower);

        //Create the detail message that will be outputted
        String details = "Book Title: " + selectedBookTitle.getTitle() + ", Author: " + selectedBookTitle.getAuthor() + ", Availability: " + availability;

        return details;
    }

    public ArrayList<String> getAvailableOperations() {
        ArrayList<String> operations = new ArrayList <String>();

        //If the current user is a Borrower then add borrower operations
        if (currentUser instanceof Borrower) {
            operations.add("Borrow Book");
            operations.add("Return Book");
            operations.add("Log Out");
        }

        //If the current user is a Librarian then add librarian operations
        else if (currentUser instanceof Librarian) {
            operations.add("Add Book");
            operations.add("Remove Book");
            operations.add("Log Out");
        }

        return operations;
    }

    public String getHoldInfo(Borrower borrower) {
        //Loop through every book title in the library
        for (BookTitle bookTitle : bookTitles) {

            //Check if there is anyone in the hold queue
            if (!bookTitle.getBookHoldingQueue().isEmpty()) {

                //Check if this borrower is first in the hold queue
                if (bookTitle.getBookHoldingQueue().getFirst() == borrower) {

                    //Loop through all copies of this title
                    for (BookCopy bookCopy : bookTitle.getCopies()) {

                        //If at least one copy is available, notify the borrower
                        if (bookCopy.getStatus() == BookStatus.AVAILABLE) {
                            return "Held book is available";
                        }
                    }
                }
            }
        }

        //No held title is currently available for this borrower
        return null;
    }

    //Create a getter. Cucumber assertions will inspect the notification when this getter is called
    public String getLastLoginHoldNotification() {
        return lastLoginHoldNotification;
    }

}
