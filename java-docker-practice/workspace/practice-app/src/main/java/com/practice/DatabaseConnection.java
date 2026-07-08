package com.practice;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = System.getenv("ORACLE_DB_URL");
    private static final String USER = System.getenv("ORACLE_DB_USER");
    private static final String PASSWORD = System.getenv("APP_USER_PASSWORD");

    static Connection getConnection(){
        try{
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            if(connection != null){
                System.out.println("Connection successful!");
            }
            return connection;
        }catch (SQLException e){
            System.out.println("Database connection failed!");
            System.out.println(e.getMessage());
        }
        return null;
    }

    public static void main(String[] args) throws SQLException {
        Connection connection = getConnection();
        assert connection != null;
        System.out.println(connection.getMetaData().getDatabaseProductName());
        connection.close();
    }
}
