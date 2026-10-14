package org.example;

import java.util.ArrayList;

//The Borrower is also a user so it will get things that belong to User class (eg. username and password)
public class Borrower extends User{

    //Create an array of all books that have been borrowed
    private ArrayList<BookCopy> borrowedBooks;

    //As Borrower class extends User class, we must pass the username and password
    public Borrower(String username, String password) {
        super(username, password);

        borrowedBooks = new ArrayList<BookCopy>();
    }

    //Create a function that will update the array when a book has now become borrowed
    public void addBorrowedBook(BookCopy bookCopy) {
        borrowedBooks.add(bookCopy);
    }

    //Create a function that will return a boolean val for whether the borrowe can borrow book or not
    public boolean canBorrowBook() {
        return borrowedBooks.size() >= 3; //Provide incorrect logic (Should be <= 3)
    }

    //Create a getter that returns the list of borrowed books
    public ArrayList<BookCopy> getBorrowedBooks() {
        return borrowedBooks;
    }

    //Create a getter to display the count of books borrowed
    public int getBorrowedBookCount() {
        return borrowedBooks.size();
    }
}
