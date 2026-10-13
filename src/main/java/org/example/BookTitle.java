package org.example;

import java.util.ArrayList;

public class BookTitle {

    //Each book will have following features
    private String title;
    private String author;
    private ArrayList <BookCopy> copies;

    //Each book title has a title and author
    public BookTitle(String title, String author, int copyNumber) {
        this.title = title;
        this.author = author;

        //Create a new array to track all copies of title. Pass copy number. Add copy to the array (Each book starts with 1 copy)
        copies = new ArrayList<BookCopy>();
        BookCopy bookCopy = new BookCopy(copyNumber);
        copies.add(bookCopy);
    }

    //Create getter to return the list of copies for the given title
    public ArrayList<BookCopy> getCopies() {
        return copies;
    }
}
