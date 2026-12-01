
package com.fashcolor.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    private PasswordUtil() {
        // Utility class
    }

    // Generate a secure BCrypt password hash
    public static String hashPassword(String plainPassword) {

        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty."
            );
        }

        return BCrypt.hashpw(
                plainPassword,
                BCrypt.gensalt(12)
        );
    }

    // Verify a password against its BCrypt hash
    public static boolean verifyPassword(
            String plainPassword,
            String hashedPassword) {

        if (plainPassword == null || hashedPassword == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(
                    plainPassword,
                    hashedPassword
            );
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Check whether a password is already BCrypt-hashed
    public static boolean isHashed(String password) {

        return password != null
                && password.matches(
                        "^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$"
                );
    }
}
