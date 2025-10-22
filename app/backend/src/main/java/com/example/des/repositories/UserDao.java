package com.example.des.repositories;

public interface UserDao {

    /**
     * Validates if a user exists in the database with the provided username and password.
     *
     * @param username the username of the user
     * @param password the password of the user
     * @return {@code true} if the user exists and credentials are valid; {@code false} otherwise
     */
    boolean validateUser(String username, String password);
}
