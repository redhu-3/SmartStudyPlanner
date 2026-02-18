package subject;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class SubjectManager {

    private Scanner sc = new Scanner(System.in);

    // ADD SUBJECT FOR LOGGED-IN USER
    public void addSubject(int userId) {
        System.out.print("Enter subject name: ");
        String subjectName = sc.nextLine();

        String query = "INSERT INTO subjects(subject_name, user_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, subjectName);
            ps.setInt(2, userId);
            ps.executeUpdate();
            System.out.println("Subject added successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // VIEW SUBJECTS OF LOGGED-IN USER
    public void viewSubjects(int userId) {
        String query = "SELECT subject_id, subject_name FROM subjects WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nYour Subjects:");
            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                        rs.getInt("subject_id") + " - " + rs.getString("subject_name")
                );
            }

            if (!found) {
                System.out.println("No subjects found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // SUBJECT MENU
    // Returns selected subjectId, or -1 if going back
    public int subjectMenu(int userId) {
        while (true) {
            System.out.println("\n--- Subject Menu ---");
            System.out.println("1. Add Subject");
            System.out.println("2. View Subjects");
            System.out.println("3. Select Subject");
            System.out.println("4. Logout / Back");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    addSubject(userId);
                    break;

                case 2:
                    viewSubjects(userId);
                    break;

                case 3:
                    viewSubjects(userId);
                    System.out.print("Enter subject ID to select: ");
                    int subjectId = Integer.parseInt(sc.nextLine());
                    return subjectId;

                case 4:
                    return -1; // Logout/back to main

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
