package org.example;

//The Librarian is also a type of user so it will get things that belong to User class (eg. username and password)
public class Librarian extends User{

    //As Librarian class extends User class, we must pass the username and password
    public Librarian(String username, String password) {
        super(username, password);
    }
}
