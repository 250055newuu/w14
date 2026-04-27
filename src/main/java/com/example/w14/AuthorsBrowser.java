package com.example.w14;
import java.sql.*;
import java.util.Scanner;

public class AuthorsBrowser {
    public static void main(String[] args) {
        try (Connection conn = DatabaseUtil.getConnection();
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("All authors:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM Authors")) {
                while (rs.next()) {
                    System.out.println("ID:" + rs.getInt("AuthorID") + " — " +
                            rs.getString("FirstName") + " " + rs.getString("LastName"));
                }
            }

            System.out.print("\nEnter last-name prefix to search: ");
            String prefix = scanner.nextLine();

            String query = "SELECT * FROM Authors WHERE LastName LIKE ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, prefix + "%");
                try (ResultSet rs = pstmt.executeQuery()) {
                    boolean found = false;
                    while (rs.next()) {
                        found = true;
                        System.out.println("ID:" + rs.getInt("AuthorID") + " — " +
                                rs.getString("FirstName") + " " + rs.getString("LastName"));
                    }
                    if (!found) System.out.println("No results found.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}