package org.example;

public class BorrowTransaction {

    private Borrower borrower;
    private BookCopy bookCopy;

    //Initialize with a borrower and bookCopy
    public BorrowTransaction(Borrower borrower, BookCopy bookCopy) {
        this.borrower = borrower;
        this.bookCopy = bookCopy;
    }

    //Create a getter to get borrower information during transaction phase
    public Borrower getBorrower() {
        return borrower;
    }

    //Create a getter for book copy during transaction phase
    public BookCopy getBookCopy() {
        return bookCopy;
    }
}
