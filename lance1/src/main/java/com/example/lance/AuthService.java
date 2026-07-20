package com.example.lance;

public class AuthService {
    private final IUserDAO userDAO;

    public AuthService(IUserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public String login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return "Please enter your username.";
        }
        if (password == null || password.trim().isEmpty()) {
            return "Please enter your password.";
        }

        if (!userDAO.validateLogin(username.trim(), password.trim())) {
            return "Invalid username or password.";
        }

        User user = userDAO.findByUsername(username.trim());
        if (user == null) {
            return "Invalid username or password.";
        }

        Session.getInstance().login(user);
        return null;
    }

    public String register(String username, String email, String password) {
        if (username == null || username.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            return "Please fill in all fields.";
        }

        username = username.trim();
        email = email.trim();
        password = password.trim();

        if (username.length() < 3) {
            return "Username must be at least 3 characters.";
        }
        if (password.length() < 4) {
            return "Password must be at least 4 characters.";
        }
        if (!email.contains("@")) {
            return "Please enter a valid email.";
        }
        if (userDAO.findByUsername(username) != null) {
            return "Username already taken.";
        }

        User newUser = new User(username, password, email, "CUSTOMER");
        if (!userDAO.create(newUser)) {
            return "Registration failed. Try again.";
        }

        return null;
    }

    public void logout() {
        Session.getInstance().logout();
    }
}
