package com.geberehub.util;

import com.geberehub.dao.UserDAO;
import com.geberehub.model.User;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Optional local command-line utility to provision an Administrator account securely.
 * Run with: java -cp ... com.geberehub.util.AdminSetupCLI
 */
public class AdminSetupCLI {

    public static void main(String[] args) throws SQLException {
        UserDAO userDAO = new UserDAO();
        if (userDAO.hasAnyAdmin()) {
            System.out.println("An administrator account already exists in the database.");
            return;
        }
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Admin Full Name: ");
            String fullName = scanner.nextLine().trim();
            System.out.print("Admin Email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Admin Phone: ");
            String phone = scanner.nextLine().trim();
            System.out.print("Admin Password (min 8 chars, letters + digits): ");
            String password = scanner.nextLine();

            if (!ValidationUtil.isValidEmail(email) || !ValidationUtil.isStrongPassword(password)) {
                System.err.println("Invalid email or weak password.");
                return;
            }
            User admin = new User(fullName, email.toLowerCase(), PasswordUtil.hashPassword(password), phone, "ADMIN");
            admin.setAccountStatus("ACTIVE");
            int id = userDAO.registerUser(admin);
            System.out.println("Administrator created successfully with user_id = " + id);
        }
    }
}
