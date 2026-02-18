package subtopic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import db.DBConnection;
import progresscalculator.ProgressCalculator;


public class SubtopicManager {

    private Scanner sc = new Scanner(System.in);
    private ProgressCalculator progressCalculator = new ProgressCalculator();

    // Add subtopic
    public void addSubtopic(int topicId) {
        System.out.print("Enter subtopic name: ");
        String subtopicName = sc.nextLine();

        String query = "INSERT INTO subtopics(subtopic_name, topic_id, status) VALUES (?, ?, FALSE)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, subtopicName);
            ps.setInt(2, topicId);
            ps.executeUpdate();

            System.out.println("Subtopic added successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Mark subtopic completed
    public void markCompleted(int subtopicId) {
        String query = "UPDATE subtopics SET status = TRUE WHERE subtopic_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, subtopicId);
            ps.executeUpdate();
            System.out.println("Marked as completed.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View subtopics of a topic
    public void viewSubtopics(int topicId) {
        String query = "SELECT subtopic_id, subtopic_name, status FROM subtopics WHERE topic_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, topicId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nSubtopics:");
            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(rs.getInt("subtopic_id") + " - " +
                        rs.getString("subtopic_name") + 
                        " [" + (rs.getBoolean("status") ? "Completed" : "Pending") + "]");
            }

            if (!found) System.out.println("No subtopics found.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Subtopic menu
    public void subtopicMenu(int topicId) {
        while (true) {
            System.out.println("\n--- Subtopic Menu ---");
            System.out.println("1. Add Subtopic");
            System.out.println("2. View Subtopics");
            System.out.println("3. Mark Completed");
            System.out.println("4. Show Topic Progress");
            System.out.println("5. Back");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    addSubtopic(topicId);
                    break;
                case 2:
                    viewSubtopics(topicId);
                    break;
                case 3:
                    viewSubtopics(topicId);
                    System.out.print("Enter Subtopic ID to mark completed: ");
                    int subtopicId = Integer.parseInt(sc.nextLine());
                    markCompleted(subtopicId);
                    break;
                case 4:
                    double progress = progressCalculator.calculateTopicProgress(topicId);
                    System.out.printf("Topic Progress: %.2f%%\n", progress);
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
