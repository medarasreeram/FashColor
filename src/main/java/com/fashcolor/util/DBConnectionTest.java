
package com.fashcolor.util;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {

    public static void main(String[] args) {

        System.out.println("Testing FashColor Database Connection...");

        try (Connection connection = DBConnection.getConnection()) {

            if (connection != null && connection.isValid(5)) {
                System.out.println("SUCCESS!");
                System.out.println("Database connected successfully.");
                System.out.println("Database: " +
                        connection.getCatalog());
            }

        } catch (SQLException e) {
            System.out.println("FAILED!");
            e.printStackTrace();
        }
    }
}
