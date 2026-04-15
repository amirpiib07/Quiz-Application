package service;
import model.*;
import java.util.*;

public class AuthService {
    private Map<String,User> users;
    private User currentUser;

    public AuthService() { users = DataService.loadUsers(); }

    public User login(String username, String password) {
        User user = users.get(username.toLowerCase());
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user; return user;
        }
        return null;
    }

    public boolean register(String username, String email, String password) {
        String key = username.toLowerCase();
        if (users.containsKey(key)) return false;
        users.put(key, new User(key, password, email, false));
        DataService.saveUsers(users);
        return true;
    }

    public void logout() { currentUser = null; }
    public User getCurrentUser() { return currentUser; }
    public Map<String,User> getAllUsers() { return users; }

    public void saveResult(Result result) {
        if (currentUser != null) {
            currentUser.addResult(result);
            DataService.saveUsers(users);
        }
    }
}