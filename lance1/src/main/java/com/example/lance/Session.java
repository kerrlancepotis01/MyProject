package com.example.lance;

import java.io.*;

public class Session {
    private static Session instance;
    private User currentUser;
    private static final File SESSION_FILE = new File(System.getProperty("user.home"), "session.dat");

    private Session() {}

    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
        saveSession(user);
    }

    public void logout() {
        this.currentUser = null;
        clearSession();
    }

    public boolean restoreSession() {
        User user = loadSession();
        if (user != null) {
            this.currentUser = user;
            return true;
        }
        clearSession();
        return false;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && "ADMIN".equals(currentUser.getRole());
    }

    public boolean isCustomer() {
        return currentUser != null && "CUSTOMER".equals(currentUser.getRole());
    }

    private void saveSession(User user) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SESSION_FILE))) {
            oos.writeObject(user);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private User loadSession() {
        if (!SESSION_FILE.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SESSION_FILE))) {
            return (User) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void clearSession() {
        if (SESSION_FILE.exists()) {
            SESSION_FILE.delete();
        }
    }
}
