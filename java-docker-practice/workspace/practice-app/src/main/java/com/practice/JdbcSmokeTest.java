package com.practice;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Run this first after `docker compose up` to confirm devbox can reach
 * the Oracle container over the network and that the schema loaded correctly.
 */
public class JdbcSmokeTest {

    public static void main(String[] args) throws Exception {

        String URL = System.getenv("ORACLE_DB_URL");
        System.out.println(URL);
        String USER = System.getenv("ORACLE_DB_USER");
        String PASSWORD = System.getenv("APP_USER_PASSWORD");

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT emp_name, salary FROM employees ORDER BY salary DESC")) {

            System.out.println("Connected to Oracle. Employees:");
            while (rs.next()) {
                System.out.printf(" - %-15s %,d%n", rs.getString("emp_name"), rs.getInt("salary"));
            }
        }
    }
}
