package org.example;

//The Borrower is also a user so it will get things that belong to User class (eg. username and password)
public class Borrower extends User{

    //As Borrower class extends User class, we must pass the username and password
    public Borrower(String username, String password) {
        super(username, password);
    }
}
