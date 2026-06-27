package com.practice;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Run this first after `docker compose up` to confirm devbox can reach
 * the Oracle container over the network and that the schema loaded correctly.
 *
 * From inside devbox:
 *   mvn -q compile exec:java -Dexec.mainClass="com.practice.JdbcSmokeTest"
 */
public class JdbcSmokeTest {

    // "oracle-db" is the service name from docker-compose.yml — Docker's
    // internal DNS resolves it automatically, no IP addresses needed.
    private static final String URL = "jdbc:oracle:thin:@oracle-db:1521/FREEPDB1";
    private static final String USER = "practice";
    private static final String PASSWORD = "practice123";

    public static void main(String[] args) throws Exception {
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
