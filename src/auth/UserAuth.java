package auth;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import db.DBConnection;

public class UserAuth {

    private Scanner sc = new Scanner(System.in);

    // REGISTER NEW USER
    public void register() {
        System.out.print("Enter username: ");
        String username = sc.nextLine();

        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                System.out.println("Database connection failed.");
                return;
            }

            // Check if email already exists
            String checkQuery = "SELECT * FROM users WHERE email = ?";
            PreparedStatement psCheck = conn.prepareStatement(checkQuery);
            psCheck.setString(1, email);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                System.out.println("Email already registered! Please login.");
                return;
            }

            // Insert new user
            String insertQuery =
                    "INSERT INTO users(username, email, password) VALUES (?, ?, ?)";
            PreparedStatement psInsert = conn.prepareStatement(insertQuery);
            psInsert.setString(1, username);
            psInsert.setString(2, email);
            psInsert.setString(3, password); // later: hash password
            psInsert.executeUpdate();

            System.out.println("Registration successful! You can now login.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // LOGIN EXISTING USER
    public int login() {
        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                System.out.println("Database connection failed.");
                return -1;
            }

            String query =
                    "SELECT user_id, username FROM users WHERE email = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String username = rs.getString("username");

                System.out.println("Login successful! Welcome, " + username);
                return userId;   // Pass this to SubjectManager
            } else {
                System.out.println("Invalid email or password!");
                return -1;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
}
