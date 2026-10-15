package org.example;

import java.util.ArrayList;

public class BookTitle {

    //Each book will have following features
    private String title;
    private String author;
    private int copyNumber;
    private ArrayList <BookCopy> copies;
    private ArrayList<Borrower> bookHoldingQueue;

    //Each book title has a title and author
    public BookTitle(String title, String author, int copyNumber) {
        this.title = title;
        this.author = author;
        this.copyNumber = copyNumber;

        //Create a new array to track all copies of title. Pass copy number. Add copy to the array (Each book starts with 1 copy)
        copies = new ArrayList<BookCopy>();
        BookCopy bookCopy = new BookCopy(copyNumber);
        copies.add(bookCopy);

        //Create an empty queue for the book title
        bookHoldingQueue = new ArrayList<Borrower>();
    }

    //This function will check when a borrower is allowed to place a hold
    public boolean canPlaceHold(Borrower borrower) {
        //Go through each book copy
        for (BookCopy bookCopy : copies) {
            //Check if status is available. If yes -> No need to place hold
            if (bookCopy.getStatus() == BookStatus.AVAILABLE) {
                return false;
            }
        }

        //Check for borrower name in the queue. If yes -> cannot place hold
        if (getBookHoldingQueue().contains(borrower)) {
            return false;
        }

        //Go through each borrowed book by the borrower. If book checked out -> Cannot place hold
        for (BookCopy borrowedBook : borrower.getBorrowedBooks()) {

            if (copies.contains(borrowedBook)) {
                return false;
            }
        }

        //If all the above rules are met -> Means borrower can place hold
        return true;
    }

    //Once a borrower is confirmed to be placed on hold -> Place them on hold
    public void placeHold(Borrower borrower) {
        //Only add the borrower if they are eligible to place a hold. Call the  canPlaceHold function we implemented in RESP-16 to check for eligibility
        if (canPlaceHold(borrower)) {
            getBookHoldingQueue().add(borrower);
        }
    }

    //Create getter to return the list of copies for the given title
    public ArrayList<BookCopy> getCopies() {
        return copies;
    }

    //Get the queue for a specific book title
    public ArrayList<Borrower> getBookHoldingQueue() {
        return bookHoldingQueue;
    }

    //Create a getter to return the title of the book
    public String getTitle() {
        return title;
    }

    //Create a getter to return the author of the book
    public String getAuthor() {
        return author;
    }

    public int getCopyNumber() {
        return copyNumber;
    }

    public BookCopy getAvailableCopy() {
        //Loop through every physical copy of this book title
        for (BookCopy bookCopy : copies) {

            //Return the first copy that is currently available
            if (bookCopy.getStatus() == BookStatus.AVAILABLE) {
                return bookCopy;
            }
        }

        //If no copies are available, return null
        return null;
    }

    //Create a getter that will check the book availability for given borrower
    public String getAvailabilityForBorrower(Borrower borrower) {
        //First check if there is at least one available copy
        boolean availableCopyFound = false;

        //Loop through all available book copies
        for (BookCopy bookCopy : copies) {

            //If book copy is available, change flag to true
            if (bookCopy.getStatus() == BookStatus.AVAILABLE) {
                availableCopyFound = true;
                break;
            }
        }

        //If there are no available copies, the title is unavailable
        if (!availableCopyFound) {
            return "Unavailable";
        }

        //If there is no hold queue, the available copy can be borrowed
        if (bookHoldingQueue.isEmpty()) {
            return "Available";
        }

        //If there is a hold queue, only the first borrower can borrow the title
        if (bookHoldingQueue.get(0) == borrower) {
            return "Available";
        }

        //Another borrower is ahead in the hold queue
        return "Unavailable";
    }

}
