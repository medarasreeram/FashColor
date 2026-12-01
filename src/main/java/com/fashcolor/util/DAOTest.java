
package com.fashcolor.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class DAOTest {

    public static void main(String[] args) {

        System.out.println("\n");
        System.out.println("==================================================");
        System.out.println("           FASHCOLOR DATABASE TESTING");
        System.out.println("==================================================");

        String[] tables = {
            "users",
            "addresses",
            "categories",
            "products",
            "product_variants",
            "product_images",
            "carts",
            "cart_items",
            "wishlists",
            "orders",
            "order_items",
            "payments",
            "reviews"
        };

        int passed = 0;
        int failed = 0;
        int empty = 0;
        int totalRecords = 0;

        try (Connection con = DBConnection.getConnection()) {

            System.out.println("\nDatabase connection: SUCCESS");

            for (String table : tables) {

                System.out.println("\n");
                System.out.println("--------------------------------------------------");
                System.out.println("TABLE: " + table.toUpperCase());
                System.out.println("--------------------------------------------------");

                String sql = "SELECT * FROM `" + table + "`";

                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    ResultSetMetaData metadata = rs.getMetaData();

                    int columnCount = metadata.getColumnCount();
                    int rowCount = 0;

                    // Print column names
                    System.out.println("\nCOLUMNS:");

                    for (int i = 1; i <= columnCount; i++) {
                        System.out.print(metadata.getColumnName(i));

                        if (i < columnCount) {
                            System.out.print(" | ");
                        }
                    }

                    System.out.println("\n\nRECORDS:");

                    // Print every record
                    while (rs.next()) {

                        rowCount++;

                        System.out.println("\nRecord " + rowCount + ":");

                        for (int i = 1; i <= columnCount; i++) {

                            String columnName =
                                    metadata.getColumnName(i);

                            Object value = rs.getObject(i);

                            System.out.println(
                                    columnName + " = " + value);
                        }
                    }

                    totalRecords += rowCount;

                    if (rowCount > 0) {

                        System.out.println("\nSTATUS: PASS");
                        System.out.println(
                                "Total records: " + rowCount);

                        passed++;

                    } else {

                        System.out.println("\nSTATUS: EMPTY");
                        System.out.println(
                                "Table exists, but contains no records.");

                        empty++;
                    }

                } catch (SQLException e) {

                    System.out.println("\nSTATUS: FAIL");
                    System.out.println("Error: " + e.getMessage());

                    failed++;
                }
            }

        } catch (SQLException e) {

            System.out.println("\nDATABASE CONNECTION FAILED");
            System.out.println(e.getMessage());
            return;
        }

        // Final testing report
        System.out.println("\n\n");
        System.out.println("==================================================");
        System.out.println("             FINAL TEST REPORT");
        System.out.println("==================================================");

        System.out.println("Total tables tested : " + tables.length);
        System.out.println("Tables with data    : " + passed);
        System.out.println("Empty tables        : " + empty);
        System.out.println("Failed tables       : " + failed);
        System.out.println("Total records found : " + totalRecords);

        System.out.println("==================================================");

        if (failed == 0 && empty == 0) {
            System.out.println("RESULT: ALL TABLES PASSED!");
        } else {
            System.out.println("RESULT: SOME TABLES NEED ATTENTION.");
        }

        System.out.println("==================================================");
    }
}
