# README

Name: Samir Patel

Student Number: 101265943

Course: COMP4004 - Assignment 2

## 1. Ambiguities and Assumptions

- No conflict or gap in assignment specification

## 2. Changes to Assignment 1 Code for BDD

The Assignment 1 library implementation was reused, rather than rewritten. The following testability changes were made on the Assignment 2 branch:

## **Changes that were made:**

### Login hold-notification

Previously when working on Assignment 1 I did not have a place where the notification was stored. Only within the Main.java class was I calling an existing function to verify the message through console

As we are using Cucumber for this assignment my scenarios were going to use the notification message to see if it was matching and a way to retrieve it 

- Added **lastLoginHoldNotification** to **LibrarySystem.java** to store hold notifications
- Updated **login()** function ****to check if a borrower has any available holds after logging in. Will then give that borrower the notification
- Added getter for **lastLoginHoldNotification** called **getlastLoginHoldNotification()** so BDD tests can check the notification

### Return eligibility message

- Added getter called **getReturnEligibilityMessage()** to report when there are no books to return by the borrower
- The reason behind this is because one of the rules requires an observable rejection message when a borrower with no borrowed titles attempts a return. The original message was printed in **Main.java** which Cucumber step definitions must not call

## 3. How to Run

### Required environment

- IntelliJ IDEA Community Edition **2026.x**
- Oracle OpenJDK **25.x** (Project SDK and Maven compiler target)
- Maven (use with IntelliJ)
- JUnit Jupiter **6.1.3**
- Cucumber for Java **8.0.4**
- Git and GitHub

### Instructions

1. Clone the GitHub repository and check out the Assignment 2 branch:
    
    **git clone -b A2-Patel-Samir-101265943 <REPOSITORY_URL>**
    
2. Open the cloned project folder in IntelliJ IDEA.
3. Set **Project SDK** to Java 25
4. Let IntelliJ import the Maven project. If prompted, click **Load Maven Changes**, or use **Reload All Maven Projects**
5. In the project view, navigate to src/test/java/runners/TestRunner.java.
6. Click the green Run button to test all scenarios created for the use cases

## 4. Initial Data

A new **LibrarySystem** initializes f**ive borrowers, two librarians, and 20 book titles**, each with **one physical copy**. Copy numbers are unique in the initial dataset. This is the same initial data from A1

**Borrowers (username, password):**
("Samir", "sam.123")
("Ben", "booklover23")
("Tim", "i_liketoRead47")
("Pam", "hardcoverLover")
("Mort", "ineedsome@coffee")

**Librarians (username, password):**
("Ruth", "keep!quiet")
("Rachael", "bestLibrarianEver_")

**Book Titles (Book Name, Author, copyNumber)**
("A Game of Thrones (A Song of Ice and Fire, #1)", "George R.R. Martin", 1)
("The Secret History", "Donna Tartt", 2)
("The Picture of Dorian Gray", "Oscar Wilde", 3)
("1984", "George Orwell", 4)
("Dungeon Crawler Carl", "Matt Dinniman", 5)
("Piranesi", "Susanna Clarke", 6)
("Project Hail Mary", "Andy Weir", 7)
("The Seven Year Slip", "Ashley Poston", 8)
("Red Rising (Red Rising Saga, #1", "Pierce Brown", 9)
("The Great Gatsby", "F. Scott Fitzgerald", 10)
("Funny Story", "Emily Henry", 11)
("The Silent Patient", "Alex Michaelides", 12)
("Gone Girl", "Gillian Flynn", 13)
("And Then There Were None", "Agatha Christie", 14)
("Recursion", "Blake Crouch", 15)
("The Hobbit", "J. R. R. Tolkien", 16)
("11/22/63", "Stephen King", 17)
("Verity", "Colleen Hoover", 18)
("Frankenstein", "Mary Shelly", 19)
("The Brothers Karamazov", "Fyodor Dostoevsky", 20)
