package com.hit.service;

import com.hit.dao.UserDaoImpl;
import com.hit.dm.User;
import java.util.List;

public class UserService {
    private final UserDaoImpl userDao;

    public UserService(UserDaoImpl userDao) {
        this.userDao = userDao;
    }

    // Checking User existence
    public User login(String email, String password) {
        List<User> users = userDao.readFromFile();
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) {
                return u;
            }
        }

        return null;
    }

    // Register a new user
    public boolean register(String email, String password, String firstName, String lastName) {
        List<User> users = userDao.readFromFile();

        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return false;
            }
        }

        users.add(new User(email, password, firstName, lastName, "USER"));
        userDao.writeToFile(users);

        return true;
    }
}