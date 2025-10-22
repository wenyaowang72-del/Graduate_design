package com.example.des.repositories.impl;


import com.example.des.repositories.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * UserDaoImpl is the concrete implementation of {@link UserDao}.
 * It interacts with the database to validate user credentials.
 * @author  Yuxing
 * @version 1.0
 */
@Repository
public class UserDaoImpl implements UserDao {

    private final JdbcTemplate jdbcTemplate;
    @Autowired
    public UserDaoImpl(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Validates if a user exists in the database with the provided username and password.
     *
     * @param username the username of the user
     * @param password the password of the user
     * @return {@code true} if the user exists and credentials are valid; {@code false} otherwise
     */
    @Override
    public boolean validateUser(String username, String password) {
        String sql = "SELECT COUNT(*) FROM student WHERE student_name = ? AND password = ?";
        Integer count = jdbcTemplate.queryForObject(sql, new Object[]{username, password}, Integer.class);
        return count != null && count > 0;
    }
}