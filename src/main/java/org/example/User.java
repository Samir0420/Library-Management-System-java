package org.example;

public class User {

    //Each user will have a username and password
    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    //Create a getter to get the username of each person
    public String getUsername() {
        return username;
    }

    //Create getter to get the password by each person
    public String getPassword() {
        return password;
    }
}
