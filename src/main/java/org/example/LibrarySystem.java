package org.example;

import java.util.ArrayList;

public class LibrarySystem {

    private ArrayList<BookTitle> bookTitles;

    public LibrarySystem() {
        //Create new array with all book titles (Initialize 20 unique books at the start)
        bookTitles = new ArrayList<BookTitle>();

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
        bookTitles.add(new BookTitle("The Love of My Afterlife", "Kristy Greenwood", 10));
        bookTitles.add(new BookTitle("Funny Story", "Emily Henry", 11));
        bookTitles.add(new BookTitle("The Silent Patient", "Alex Michaelides", 12));
        bookTitles.add(new BookTitle("Gone Girl", "Gillian Flynn", 13));
        bookTitles.add(new BookTitle("And Then There Were None", "Agatha Christie", 14));
        bookTitles.add(new BookTitle("Recursion", "Blake Crouch", 15));
        bookTitles.add(new BookTitle("Verity", "Colleen Hoover", 16));
        bookTitles.add(new BookTitle("11/22/63", "Stephen King", 17));
        bookTitles.add(new BookTitle("The Unhoneymooners", "Christina Lauren", 18));
        bookTitles.add(new BookTitle("Frankenstein", "Mary Shelly", 19));
        bookTitles.add(new BookTitle("The Brothers Karamazov", "Fyodor Dostoevsky", 20));
    }

    //Create a getter to return the list of all book titles in collection
    public ArrayList<BookTitle> getBookTitles(){
        return bookTitles;
    }

    //Create a getter to get all people that have borrowed a book (They will be added to the Borrower list)
    public ArrayList<Borrower> getBorrowers() {
        return new ArrayList<Borrower>();
    }

    //Create a getter to get all people who are librarians (Can have more than 1 librarian)
    public ArrayList<Librarian> getLibrarians() {
        return new ArrayList<Librarian>();
    }


}
