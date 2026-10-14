package org.example;

public class BookCopy {

    private int copyNumber;
    private BookStatus status;

    //Each book will have a copy number and its status (Initialize to be AVAILABLE at the start)
    public BookCopy(int copyNumber) {
        this.copyNumber= copyNumber;
        this.status = BookStatus.AVAILABLE;
    }

    //Create getter to return copyNumber
    public int getCopyNumber() {
        return copyNumber;
    }

    //Create getter to return book status
    public BookStatus getStatus() {
        return status;
    }

    //Create a setter that sets the status of the book
    public void setStatus(BookStatus status) {
        this.status = status;
    }
}
