package org.example;

//Import the @Test annotation from JUnit to indicate when method is a test
import org.junit.jupiter.api.Test;

//Import JUnit assertion methods such as assertEquals()
import static org.junit.jupiter.api.Assertions.*;

public class LibrarySystemTest {

    //RESP-01: System book collection initialization

    //RESP_01_test_1() - System initializes with 20 book titles
    @Test
    void RESP_01_test_1() {
        //Create new library system with 20 initialized starting books
        LibrarySystem librarySystem = new LibrarySystem();

        //The system should have 20 book titles at the start
        int numberOfBookTitles = librarySystem.getBookTitles().size();

        //Confirm if there are 20 books (Will fail)
        assertEquals(20, numberOfBookTitles);
    }

    //RESP_01_test_2() - Each initialized book title has exactly one copy
    @Test
    void RESP_01_test_2() {
        //Create new library system with 20 initialized starting books
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the starting collection was initialized (Will fail)
        assertEquals(20, librarySystem.getBookTitles().size());

        //Every starting book title should have exactly one copy
        for (BookTitle bookTitle : librarySystem.getBookTitles()) {
            int numberOfCopies = bookTitle.getCopies().size();

            //Check if each book has 1 copy
            assertEquals(1, numberOfCopies);
        }
    }

    //RESP_01_test_3() - Each initialized book copy has status AVAILABLE
    @Test
    void RESP_01_test_3() {
        //Create new library system with 20 initialized starting books
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the starting collection was initialized (Will fail)
        assertEquals(20, librarySystem.getBookTitles().size());

        //Every starting book copy should have status AVAILABLE
        for (BookTitle bookTitle : librarySystem.getBookTitles()) {
            BookCopy bookCopy = bookTitle.getCopies().get(0);

            //Confirm if each book is AVAILABLE
            assertEquals(BookStatus.AVAILABLE, bookCopy.getStatus());
        }
    }

    //RESP_01_test_4() - Each initialized book copy number is unique
    @Test
    void RESP_01_test_4() {
        //Create new library system with 20 initialized starting books
        LibrarySystem librarySystem = new LibrarySystem();

        //Make sure the starting collection was initialized (Will fail)
        assertEquals(20, librarySystem.getBookTitles().size());

        //Check every pair of book copies to make sure no two copies have the same copy number
        for (int i = 0; i < librarySystem.getBookTitles().size(); i++) {

            //Get book copy number of the first book
            BookCopy currentBookCopy = librarySystem.getBookTitles().get(i).getCopies().get(0);

            for (int j = i + 1; j < librarySystem.getBookTitles().size(); j++) {

                //Loop through each other book other that current book
                BookCopy otherBookCopy = librarySystem.getBookTitles().get(j).getCopies().get(0);

                //Compare copyNumbers of the books to make sure unique
                boolean copyNumbersAreDifferent = currentBookCopy.getCopyNumber() != otherBookCopy.getCopyNumber();

                assertEquals(true, copyNumbersAreDifferent);
            }
        }
    }
}