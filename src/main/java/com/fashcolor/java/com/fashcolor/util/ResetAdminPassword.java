
package com.fashcolor.util;

import com.fashcolor.model.User;
import com.fashcolor.service.UserService;

public class ResetAdminPassword {

    public static void main(String[] args) {

        UserService userService = new UserService();

        String email = "admin@fashcolor.com";

        // Replace this with your own strong password.
        String newPassword = "ChangeThis@2026";

        User admin = userService.getUserByEmail(email);

        if (admin == null) {
            System.out.println("Admin account not found.");
            return;
        }

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            System.out.println("This account is not an ADMIN.");
            return;
        }

        boolean updated = userService.updatePassword(
                admin.getUserId(), newPassword
        );

        if (updated) {
            System.out.println("Admin password updated successfully.");
        } else {
            System.out.println("Password update failed.");
        }
    }
}
