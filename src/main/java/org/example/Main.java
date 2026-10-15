package org.example;

import java.util.ArrayList;
import java.util.Scanner; //Use for user input

public class Main {

    public static void main(String[] args) {

        //Create a new scanner to collect user input
        Scanner scanner = new Scanner(System.in);

        //Create a new library system
        LibrarySystem librarySystem = new LibrarySystem();

        System.out.println("=================================");
        System.out.println("    Library Management System    ");
        System.out.println("=================================");

        //Keep the system running until the user closes the program
        while (true) {
            loginUser(scanner, librarySystem);

            User currentUser = librarySystem.getCurrentUser();

            //Open the correct menu depending on the user's role
            if (currentUser instanceof Borrower) {
                borrowerMenu(
                        scanner,
                        librarySystem,
                        (Borrower) currentUser
                );
            }
            else if (currentUser instanceof Librarian) {
                librarianMenu(
                        scanner,
                        librarySystem,
                        (Librarian) currentUser
                );
            }
        }
    }


    //========================================================
    // Function that handles the user logging in loop
    //========================================================

    public static void loginUser(Scanner scanner, LibrarySystem librarySystem) {

        //Continue asking until valid credentials are entered
        while (librarySystem.getCurrentUser() == null) {

            System.out.println("Login");

            //Ask user for username and password
            System.out.print("Username: ");
            String username = scanner.nextLine();

            System.out.print("Password: ");
            String password = scanner.nextLine();

            //Run the login method using username and password provided
            librarySystem.login(username, password);

            //If invalid credentials -> Mention invalid -> Loop again and ask user again
            if (librarySystem.getCurrentUser() == null) {
                System.out.println();
                System.out.println("Invalid username or password.");
            }
            //Else valid credentials -> Let user know that login is successful
            else {
                System.out.println();
                System.out.println("Login successful.");

                //Check if any notifications for when the borrower signs in
                if (librarySystem.getCurrentUser() instanceof Borrower) {
                    Borrower borrower = (Borrower) librarySystem.getCurrentUser();
                    String notification = librarySystem.getHoldInfo(borrower);

                    //If there is notification -> Display when loggin in
                    if (notification != null) {
                        System.out.println(notification);
                    }
                }
            }
        }
    }


    //========================================================
    // BORROWER MENU
    //========================================================

    public static void borrowerMenu(Scanner scanner, LibrarySystem librarySystem, Borrower borrower) {

        boolean loggedIn = true;

        //Create a loop that keeps running until user logs out
        while (loggedIn) {
            //Present options
            System.out.println();
            System.out.println("Borrower Menu");
            System.out.println("1. Borrow Book");
            System.out.println("2. Return Book");
            System.out.println("3. Log Out");

            //Take in user input for the choice that is selected
            int choice = readInt(scanner, "Choose an option: ");

            //If choice is 1, run borrowBook method
            if (choice == 1) {
                borrowBook(scanner, librarySystem, borrower);
            }
            //If choice is 2, run returnBook method
            else if (choice == 2) {
                returnBook(scanner, librarySystem, borrower);
            }
            //If choice is 3 -> Run logout method -> Change flag condition for while loop
            else if (choice == 3) {
                librarySystem.logout();
                System.out.println();
                System.out.println("Logged out successfully.");

                loggedIn = false;

            }
            //Else choice was not one of the 3 present
            else {

                System.out.println("Invalid option.");
            }
        }
    }


    //========================================================
    // BORROW BOOK
    //========================================================

    public static void borrowBook(Scanner scanner, LibrarySystem librarySystem, Borrower borrower) {

        System.out.println();
        System.out.println("Borrow Book");

        //Print out how many books have been borrowed by the user (Indicates 3 books borrowed limit)
        System.out.println("Books currently borrowed: " + borrower.getBorrowedBookCount() + "/3");

        //Grab the book titles from the library system
        ArrayList<BookTitle> bookTitles = librarySystem.getBookTitles();

        //Display all book titles
        System.out.println();
        System.out.println("Available Library Collection:");

        //Loop through each booTitle in the array
        for (int i = 0; i < bookTitles.size(); i++) {
            BookTitle bookTitle = bookTitles.get(i);

            //Store the availability for the borrower
            String availability = bookTitle.getAvailabilityForBorrower(borrower);

            String displayStatus = availability;

            //If every physical copy is checked out, make that clear
            if (availability.equals("Unavailable") && bookTitle.getAvailableCopy() == null) {
                displayStatus = "Unavailable (Checked Out)";
            }

            //Display book name - author - availability status
            System.out.println((i + 1) + ". " + bookTitle.getTitle() + " - " + bookTitle.getAuthor() + " - " + displayStatus);
        }

        //Store the book selection inputted by user
        int selection = readInt(scanner, "Select a book number: ");

        //Handle invalid input -> Returns back to home screen
        if (selection < 1 || selection > bookTitles.size()) {
            System.out.println("Invalid book selection.");
            return;
        }

        //Adjust for index as we start by 0
        BookTitle selectedBookTitle = bookTitles.get(selection - 1);
        librarySystem.selectBookTitle(selectedBookTitle);

        System.out.println();
        System.out.println(librarySystem.getBorrowingDetails(borrower));

        //Check what was the availability of the selected book
        String availability = selectedBookTitle.getAvailabilityForBorrower(borrower);

        //Book is unavailable
        if (availability.equals("Unavailable")) {
            System.out.println();
            System.out.println("This book is currently unavailable.");

            //Check whether borrower is eligible to place a hold
            if (selectedBookTitle.canPlaceHold(borrower)) {

                //Ask user if you want book placed on hold
                System.out.print("Would you like to place a hold? (Y/N): ");
                String holdChoice = scanner.nextLine();

                //If selected Y -> Place hold
                if (holdChoice.equalsIgnoreCase("Y")) {
                    selectedBookTitle.placeHold(borrower);
                    System.out.println("Hold placed successfully.");
                }
            }
            //If queue is full and hold not possible -> Display error message to user
            else {
                System.out.println("You cannot place a hold on this title.");
            }

            return;
        }

        //Means book available -> Confirm if user wants to borrow
        System.out.print("Confirm borrowing this book? (Y/N): ");

        String confirmation = scanner.nextLine();

        //If user typed anything except Y -> Cancel borrow
        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Borrowing cancelled.");
            return;
        }

        //User reached borrowing limit (more than 3)
        if (!librarySystem.canBorrowSelectedBook(borrower)) {
            System.out.println("Maximum borrowing limit of 3 books has been reached.");
            return;
        }

        //Book can be borrowed -> Get available copy for borrower
        BookCopy availableCopy = selectedBookTitle.getAvailableCopy();

        //if copy not found -> let user know
        if (availableCopy == null) {
            System.out.println("No available physical copy could be found.");
            return;
        }

        //All checks passed -> Record borrow transaction -> Add book -> Change status
        librarySystem.recordBorrowTransaction(borrower, availableCopy);
        librarySystem.updateBorrowStatusAfterTransaction(borrower, availableCopy);

        //Remove borrower from hold queue if necessary
        librarySystem.removeBorrowerFromHoldQueue(borrower, selectedBookTitle);

        //Get confirmation that book has been borrowed
        String borrowingConfirmation = librarySystem.getBorrowingConfirmation(borrower, availableCopy);

        System.out.println();
        if (borrowingConfirmation != null) {
            System.out.println(borrowingConfirmation);
        }
    }


    //========================================================
    // RETURN BOOK
    //========================================================

    public static void returnBook(Scanner scanner, LibrarySystem librarySystem, Borrower borrower) {

        System.out.println();
        System.out.println("Return Book");

        //Check if the borrower can even return a book (Nothing borrowed)
        if (!librarySystem.canReturnBook(borrower)) {
            System.out.println("You currently have no books to return.");

            return;
        }

        //Get all the borrowed books from the user
        ArrayList<BookCopy> borrowedBooks = librarySystem.getBorrowedBooksFor(borrower);

        System.out.println();
        System.out.println("Currently Borrowed Books:");

        //Loop through all the books borrowed -> Display book name and author
        for (int i = 0; i < borrowedBooks.size(); i++) {

            BookCopy bookCopy = borrowedBooks.get(i);
            BookTitle bookTitle = findBookTitleForCopy(librarySystem, bookCopy);

            if (bookTitle != null) {
                System.out.println((i + 1) + ". " + bookTitle.getTitle() + " - " + bookTitle.getAuthor());
            }
        }

        //Ask user to input which book is going to be returned
        int selection = readInt(scanner, "Select a book to return: ");

        //If user selects value outside of given values -> Return to home screen
        if (selection < 1 || selection > borrowedBooks.size()) {
            System.out.println("Invalid book selection.");

            return;
        }

        BookCopy selectedCopy = borrowedBooks.get(selection - 1);
        BookTitle selectedTitle = findBookTitleForCopy(librarySystem, selectedCopy);

        if (selectedTitle == null) {
            System.out.println("Unable to locate the selected book.");

            return;
        }

        //All checks passed -> Start return book process
        librarySystem.processReturn(borrower, selectedCopy);

        //If borrowers are waiting, record the notification that will be sent out to the next in line
        if (!selectedTitle.getBookHoldingQueue().isEmpty()) {
            librarySystem.recordHoldNotification(selectedTitle);
        }

        //Store the message confirming the return of the book
        String returnConfirmation = librarySystem.getReturnConfirmation(borrower, selectedCopy);

        //Display the book
        if (returnConfirmation != null) {
            System.out.println();
            System.out.println(returnConfirmation);
        }
    }


    //========================================================
    // LIBRARIAN MENU
    //========================================================

    public static void librarianMenu(Scanner scanner, LibrarySystem librarySystem, Librarian librarian) {

        boolean loggedIn = true;

        //When a librarian has logged in, do similar loop as before but with librarian options
        while (loggedIn) {

            System.out.println();
            System.out.println("Librarian Menu");
            System.out.println("1. Add Book");
            System.out.println("2. Remove Book");
            System.out.println("3. Log Out");

            //Ask librarian to input their choice
            int choice = readInt(scanner, "Choose an option: ");

            //If choice is 1 -> Run method of addBook
            if (choice == 1) {
                addBook(scanner, librarySystem);
            }

            //If choice is 2, run the removeBook method
            else if (choice == 2) {
                removeBook(scanner, librarySystem);
            }

            //If the choice is 3 -> logout -> Display message
            else if (choice == 3) {
                librarySystem.logout();
                System.out.println();
                System.out.println("Logged out successfully.");

                loggedIn = false;
            }

            //Else the option entered is invalid
            else {
                System.out.println("Invalid option.");
            }
        }
    }


    //========================================================
    // ADD BOOK
    //========================================================

    public static void addBook(Scanner scanner, LibrarySystem librarySystem) {

        System.out.println();
        System.out.println("Add Book");

        //Prompt for the name of the book user wants to add -> store user input
        System.out.print("Enter book title: ");
        String title = scanner.nextLine();

        //Prompt for the author the user wants to add -> Store the input
        System.out.print("Enter author: ");
        String author = scanner.nextLine();

        //Call the helper function to reach an integer (With steps to handle incorrect inputs)
        int copyNumber = readInt(scanner, "Enter copy number: ");

        //If copyNumber not unique -> Try again
        if (!librarySystem.isCopyNumberUnique(copyNumber)) {
            System.out.println();
            System.out.println("That copy number is already being used.");

            return;
        }

        //Pass in the title and confirm if it is already existing or not
        BookTitle existingTitle = librarySystem.findBookTitle(title);
        BookCopy addedCopy;

        //if null -> Means new title given
        if (existingTitle == null) {
            //Create a new book in the library system and add it
            BookTitle newBookTitle = librarySystem.createNewBookTitle(title, author, copyNumber);
            addedCopy = newBookTitle.getCopies().getFirst();
        }

        //Else existing title -> Add a copy to the collection
        else {
            //Check if holds on queue. If holds then cannot add a copy
            if (!librarySystem.canAddCopyToTitle(existingTitle)) {
                System.out.println();
                System.out.println("A copy cannot be added while borrowers are waiting in the hold queue.");

                return;
            }

            //Means a copy can be added to an existing book
            addedCopy = librarySystem.addCopyToExistingTitle(existingTitle, copyNumber);
        }

        //Get confirmation that the copy was added
        String confirmation = librarySystem.getAddBookConfirmation(addedCopy);

        //Print out the confirmation if added
        if (confirmation != null) {
            System.out.println();
            System.out.println(confirmation);
        }
    }


    //========================================================
    // REMOVE BOOK
    //========================================================

    public static void removeBook(Scanner scanner, LibrarySystem librarySystem) {

        System.out.println();
        System.out.println("Remove Book");

        //Get a list of all the book titles that exist
        ArrayList<BookTitle> bookTitles = librarySystem.getBookTitlesForRemoval();

        //Edge case: If no books in the library -> Display warning message
        if (bookTitles.isEmpty()) {
            System.out.println("There are no books in the library.");

            return;
        }

        //Loop through every book title -> Display title with author (Similar to what was done previously)
        for (int i = 0; i < bookTitles.size(); i++) {
            BookTitle bookTitle = bookTitles.get(i);

            System.out.println();
            System.out.println((i + 1) + ". " + bookTitle.getTitle() + " - " + bookTitle.getAuthor());

            //Librarian is allowed to see copy information and their availability status -> Display accordingly
            for (BookCopy bookCopy : bookTitle.getCopies()) {

                System.out.println("   Copy #" + bookCopy.getCopyNumber() + " - " + bookCopy.getStatus());
            }
        }

        //Pass in a number to select which book title will be removed
        int titleSelection = readInt(scanner, "Select a book title: ");

        //Handle invalid inputs out of range
        if (titleSelection < 1 || titleSelection > bookTitles.size()) {
            System.out.println("Invalid title selection.");

            return;
        }

        //Get the book title selected adjusting for index (Start at 0 index)
        BookTitle selectedTitle = bookTitles.get(titleSelection - 1);

        ArrayList<BookCopy> copies = selectedTitle.getCopies();

        //Display all the copies of the selected book
        System.out.println();
        System.out.println("Copies of " + selectedTitle.getTitle() + ":");

        //Loop through each book copy -> Display the numebr and status next to it
        for (int i = 0; i < copies.size(); i++) {
            BookCopy bookCopy = copies.get(i);

            System.out.println((i + 1) + ". Copy #" + bookCopy.getCopyNumber() + " - " + bookCopy.getStatus());
        }

        //Now select the specific copy to remove for inputted title
        int copySelection = readInt(scanner, "Select a copy to remove: ");

        //Handle invalid inputs
        if (copySelection < 1 || copySelection > copies.size()) {
            System.out.println("Invalid copy selection.");

            return;
        }

        //Get the selected copy adjusting the index
        BookCopy selectedCopy = copies.get(copySelection - 1);

        //Check if that copy can even be removed (May be on hold)
        if (!librarySystem.canRemoveBookCopy(selectedTitle, selectedCopy)) {
            System.out.println();
            System.out.println("This copy cannot be removed because it is checked out or the title has an active hold queue.");

            return;
        }

        //Else remove the book, store the confirmation and output the confirmation that a book has been removed
        librarySystem.removeBookCopy(selectedTitle, selectedCopy);
        String confirmation = librarySystem.getRemovalConfirmation(selectedTitle, selectedCopy);

        if (confirmation != null) {
            System.out.println();
            System.out.println(confirmation);
        }
    }


    //========================================================
    // HELPER - FIND TITLE BELONGING TO A PHYSICAL COPY
    //========================================================

    public static BookTitle findBookTitleForCopy(LibrarySystem librarySystem, BookCopy bookCopy) {

        //Loop through every book title and return book title given a bookCopy
        for (BookTitle bookTitle : librarySystem.getBookTitles()) {
            if (bookTitle.getCopies().contains(bookCopy)) {
                return bookTitle;
            }
        }

        return null;
    }


    //========================================================
    // HELPER - READ INTEGER SAFELY
    //========================================================

    //Create this readInt helper function which can safely handle inputs without crashing the simulation and throwing out an error
    public static int readInt(Scanner scanner, String message) {

        while (true) {
            System.out.print(message);

            //Take the inputted value
            String input = scanner.nextLine();

            //Use a try and catch to verify if number is valid or not
            try {
                return Integer.parseInt(input);
            }
            catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}