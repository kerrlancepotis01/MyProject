package com.example.lance;

import java.util.List;

public interface IUserDAO {
    User findById(int id);
    User findByUsername(String username);
    boolean create(User user);
    List<User> findAll();
    boolean update(User user);
    boolean updateProfile(User user);
    boolean delete(int id);
    boolean validateLogin(String username, String password);
}
