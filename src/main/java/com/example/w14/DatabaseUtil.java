package com.example.w14;
import java.sql.*;

public class DatabaseUtil{
    private static final String URL=
            "jdbc:mysql://localhost:3306/book";
    private static final String USER="root";
    private static final String PASSWORD="Monab2007.";
    public static Connection getConnection()
    throws SQLException{
        return DriverManager.getConnection(
                URL,USER,PASSWORD);
    }
}