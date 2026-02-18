package topic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import db.DBConnection;
import subtopic.SubtopicManager;

public class TopicManager {

    private Scanner sc = new Scanner(System.in);

    // ADD TOPIC UNDER A SUBJECT
    public void addTopic(int subjectId) {
        System.out.print("Enter topic name: ");
        String topicName = sc.nextLine();

        System.out.print("Enter target date (YYYY-MM-DD): ");
        String targetDate = sc.nextLine();

        String query = "INSERT INTO topics(topic_name, subject_id, target_date) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, topicName);
            ps.setInt(2, subjectId);
            ps.setString(3, targetDate);
            ps.executeUpdate();

            System.out.println("Topic added successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // VIEW TOPICS OF A SUBJECT
    public void viewTopics(int subjectId) {
        String query = "SELECT topic_id, topic_name, target_date FROM topics WHERE subject_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, subjectId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nTopics:");
            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                        rs.getInt("topic_id") + " - " +
                        rs.getString("topic_name") +
                        " (Target: " + rs.getDate("target_date") + ")"
                );
            }

            if (!found) {
                System.out.println("No topics found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // TOPIC MENU
    // Returns selected topicId, or -1 if going back
    public int topicMenu(int subjectId) {
        SubtopicManager subManager = new SubtopicManager();

        while (true) {
            System.out.println("\n--- Topic Menu ---");
            System.out.println("1. Add Topic");
            System.out.println("2. View Topics");
            System.out.println("3. Select Topic");
            System.out.println("4. Back");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    addTopic(subjectId);
                    break;

                case 2:
                    viewTopics(subjectId);
                    break;

                case 3:
                    viewTopics(subjectId);
                    System.out.print("Enter topic ID to select: ");
                    int topicId = Integer.parseInt(sc.nextLine());
                    // Navigate to Subtopic Menu
                    subManager.subtopicMenu(topicId);
                    break;

                case 4:
                    return -1; // back to subject menu

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}

