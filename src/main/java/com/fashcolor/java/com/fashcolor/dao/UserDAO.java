
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.User;

public interface UserDAO {

    // Register a new user
    boolean registerUser(User user);
    
 // Login user
    User loginUser(String email, String password);

    // Find user by ID
    User getUserById(int userId);

    // Find user by email
    User getUserByEmail(String email);

    // Get all users
    List<User> getAllUsers();

    // Update user profile details
    boolean updateUser(User user);

    // Update user password
    boolean updatePassword(int userId, String newPassword);

    // Update user role
    boolean updateUserRole(int userId, String role);

    // Check whether email already exists
    boolean emailExists(String email);

    // Check whether phone number already exists
    boolean phoneExists(String phone);

    // Get users by role
    List<User> getUsersByRole(String role);

    // Search users by name or email
    List<User> searchUsers(String keyword);

    // Activate or deactivate a user
    boolean updateUserStatus(int userId, boolean active);

    // Delete user by ID
    boolean deleteUser(int userId);
}
