package com.example.des.models;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The User class represents a user entity in the system.
 * It holds the user's username and password.
 *
 * <p>This class is used for authentication and storing user data.</p>
 *
 * @author Yuxing
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    /**
     * The username of the user.
     */
    private String username;
    /**
     * The password of the user.
     */
    private String password;
}