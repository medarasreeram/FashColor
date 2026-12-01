
package com.fashcolor.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Database details
    private static final String URL =
            "jdbc:mysql://localhost:3306/fashcolor_db";

    private static final String USERNAME = "root";

    private static final String PASSWORD = "Sreeram@1234";

    // Load MySQL JDBC Driver
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL JDBC Driver Loaded Successfully!");

        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    // Establish JDBC Connection
    public static Connection getConnection() throws SQLException {

        Connection connection = DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );

        System.out.println("Database Connected Successfully!");

        return connection;
    }
}
