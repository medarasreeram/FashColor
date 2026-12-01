
package com.fashcolor.service;

import java.util.List;

import com.fashcolor.dao.UserDAO;
import com.fashcolor.dao.impl.UserDAOImpl;
import com.fashcolor.model.User;
import com.fashcolor.util.PasswordUtil;

public class UserService {

    private final UserDAO userDAO;

    // Default constructor
    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    // Constructor for dependency injection
    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    // Register a new user
    public boolean registerUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        if (user.getFirstName() == null || user.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required.");
        }

        if (user.getLastName() == null || user.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required.");
        }

        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("CUSTOMER");
        }

        return userDAO.registerUser(user);
    }

    // Login user
    public User loginUser(String email, String password) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        User user = userDAO.loginUser(email.trim(), password);

        if (user != null) {
            user.setPassword(null);
        }

        return user;
    }

    // Verify current password before allowing a password change
    public boolean verifyCurrentPassword(int userId, String currentPassword) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (currentPassword == null || currentPassword.isEmpty()) {
            return false;
        }

        User user = userDAO.getUserById(userId);

        if (user == null || user.getPassword() == null) {
            return false;
        }

        String storedPassword = user.getPassword();

        if (PasswordUtil.isHashed(storedPassword)) {
            return PasswordUtil.verifyPassword(
                    currentPassword, storedPassword
            );
        }

        // Support older accounts that still have plaintext passwords
        boolean matches = storedPassword.equals(currentPassword);

        if (matches) {
            // Upgrade the old password to BCrypt
            userDAO.updatePassword(
                    userId,
                    PasswordUtil.hashPassword(currentPassword)
            );
        }

        return matches;
    }

    // Get user by ID
    public User getUserById(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return userDAO.getUserById(userId);
    }

    // Get user by email
    public User getUserByEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        return userDAO.getUserByEmail(email.trim());
    }

    // Get all users
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    // Update user profile
    public boolean updateUser(User user) {

        if (user == null || user.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user details.");
        }

        if (user.getFirstName() == null
                || user.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required.");
        }

        if (user.getLastName() == null
                || user.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required.");
        }

        if (user.getEmail() == null
                || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        user.setFirstName(user.getFirstName().trim());
        user.setLastName(user.getLastName().trim());
        user.setEmail(user.getEmail().trim());

        return userDAO.updateUser(user);
    }

    // Update user password
    public boolean updatePassword(int userId, String newPassword) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (newPassword == null || newPassword.isEmpty()) {
            throw new IllegalArgumentException("New password is required.");
        }

        if (newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        return userDAO.updatePassword(userId, newPassword);
    }

    // Update user role
    public boolean updateUserRole(int userId, String role) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role is required.");
        }

        return userDAO.updateUserRole(userId, role.trim());
    }

    // Check email existence
    public boolean emailExists(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        return userDAO.emailExists(email.trim());
    }

    // Check phone existence
    public boolean phoneExists(String phone) {

        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required.");
        }

        return userDAO.phoneExists(phone.trim());
    }

    // Get users by role
    public List<User> getUsersByRole(String role) {

        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role is required.");
        }

        return userDAO.getUsersByRole(role.trim());
    }

    // Search users
    public List<User> searchUsers(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword is required.");
        }

        return userDAO.searchUsers(keyword.trim());
    }

    // Update user status
    public boolean updateUserStatus(int userId, boolean active) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return userDAO.updateUserStatus(userId, active);
    }

    // Delete user
    public boolean deleteUser(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return userDAO.deleteUser(userId);
    }
}
