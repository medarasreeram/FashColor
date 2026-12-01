
package com.fashcolor.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.UserDAO;
import com.fashcolor.model.User;
import com.fashcolor.util.DBConnection;
import com.fashcolor.util.PasswordUtil;

public class UserDAOImpl implements UserDAO {

    // Register a new user with a BCrypt-hashed password
    @Override
    public boolean registerUser(User user) {

        String fullName = user.getFirstName().trim()
                + " " + user.getLastName().trim();

        String password = user.getPassword();

        if (password == null || password.isEmpty()) {
            return false;
        }

        String hashedPassword = PasswordUtil.isHashed(password)
                ? password
                : PasswordUtil.hashPassword(password);

        String sql = "INSERT INTO users "
                + "(full_name, email, password, phone, role) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, fullName);
            ps.setString(2, user.getEmail());
            ps.setString(3, hashedPassword);
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Login user using BCrypt or legacy plaintext password
    @Override
    public User loginUser(String email, String password) {

        if (email == null || password == null) {
            return null;
        }

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    User user = mapUser(rs);
                    String storedPassword = user.getPassword();

                    boolean validPassword;

                    if (PasswordUtil.isHashed(storedPassword)) {

                        validPassword = PasswordUtil.verifyPassword(
                                password, storedPassword
                        );

                    } else {

                        // Support accounts created before BCrypt
                        validPassword = storedPassword != null
                                && storedPassword.equals(password);

                        // Upgrade legacy password after successful login
                        if (validPassword) {
                            String hashedPassword =
                                    PasswordUtil.hashPassword(password);

                            updatePasswordInDatabase(
                                    user.getUserId(), hashedPassword
                            );

                            user.setPassword(hashedPassword);
                        }
                    }

                    if (validPassword) {
                        return user;
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get user by ID
    @Override
    public User getUserById(int userId) {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUser(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get user by email
    @Override
    public User getUserByEmail(String email) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUser(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get all users
    @Override
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }

    // Update user details
    @Override
    public boolean updateUser(User user) {

        String fullName = user.getFirstName().trim()
                + " " + user.getLastName().trim();

        String sql = "UPDATE users SET full_name = ?, "
                + "email = ?, phone = ?, role = ? "
                + "WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, fullName);
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getRole());
            ps.setInt(5, user.getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Update password
    @Override
    public boolean updatePassword(int userId, String newPassword) {

        if (newPassword == null || newPassword.isEmpty()) {
            return false;
        }

        String hashedPassword = PasswordUtil.isHashed(newPassword)
                ? newPassword
                : PasswordUtil.hashPassword(newPassword);

        return updatePasswordInDatabase(userId, hashedPassword);
    }

    // Internal method to save an already-hashed password
    private boolean updatePasswordInDatabase(
            int userId, String hashedPassword) {

        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Update user role
    @Override
    public boolean updateUserRole(int userId, String role) {

        String sql = "UPDATE users SET role = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, role);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Check whether email already exists
    @Override
    public boolean emailExists(String email) {

        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Check whether phone already exists
    @Override
    public boolean phoneExists(String phone) {

        String sql = "SELECT COUNT(*) FROM users WHERE phone = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get users by role
    @Override
    public List<User> getUsersByRole(String role) {

        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users WHERE role = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, role);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }

    // Search users by name, email or phone
    @Override
    public List<User> searchUsers(String keyword) {

        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users "
                + "WHERE full_name LIKE ? "
                + "OR email LIKE ? "
                + "OR phone LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }

    // Users table does not contain an active column
    @Override
    public boolean updateUserStatus(int userId, boolean active) {

        throw new UnsupportedOperationException(
                "User status cannot be updated because the users table "
                + "does not contain an active column."
        );
    }

    // Delete user
    @Override
    public boolean deleteUser(int userId) {

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Convert database result into User object
    private User mapUser(ResultSet rs) throws SQLException {

        User user = new User();

        user.setUserId(rs.getInt("user_id"));

        String fullName = rs.getString("full_name");

        if (fullName != null) {

            String[] nameParts = fullName.trim().split("\\s+", 2);

            user.setFirstName(nameParts[0]);

            if (nameParts.length > 1) {
                user.setLastName(nameParts[1]);
            } else {
                user.setLastName("");
            }
        }

        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));

        if (rs.getTimestamp("created_at") != null) {
            user.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return user;
    }
}
