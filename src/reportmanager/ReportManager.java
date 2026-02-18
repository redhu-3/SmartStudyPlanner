package reportmanager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import db.DBConnection;
import progresscalculator.ProgressCalculator;

public class ReportManager {

    private ProgressCalculator progressCalculator = new ProgressCalculator();

    // Show overall progress for user
    public void showProgressReport(int userId) {
        double userProgress = progressCalculator.calculateUserProgress(userId);
        System.out.printf("\n=== Overall Progress ===\nUser Progress: %.2f%%\n", userProgress);
    }

    // Show weak subjects/topics
    public void showWeakAreas(int userId) {
        String querySubjects = "SELECT subject_id, subject_name FROM subjects WHERE user_id = ?";
        String queryTopics = "SELECT topic_id, topic_name FROM topics WHERE subject_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psSub = conn.prepareStatement(querySubjects)) {

            psSub.setInt(1, userId);
            ResultSet rsSub = psSub.executeQuery();

            System.out.println("\n=== Weak Areas ===");
            while (rsSub.next()) {
                int subjectId = rsSub.getInt("subject_id");
                String subjectName = rsSub.getString("subject_name");

                double subjectProgress = progressCalculator.calculateSubjectProgress(subjectId);
                if (subjectProgress < 50) { // threshold
                    System.out.println("Subject: " + subjectName + " (Progress: " + subjectProgress + "%)");
                    PreparedStatement psTopic = conn.prepareStatement(queryTopics);
                    psTopic.setInt(1, subjectId);
                    ResultSet rsTopic = psTopic.executeQuery();

                    while (rsTopic.next()) {
                        int topicId = rsTopic.getInt("topic_id");
                        double topicProgress = progressCalculator.calculateTopicProgress(topicId);
                        if (topicProgress < 50) {
                            System.out.println("   Topic: " + rsTopic.getString("topic_name") + " (Progress: " + topicProgress + "%)");
                        }
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Show upcoming deadlines (next 7 days)
    public void showUpcomingDeadlines(int userId) {
        String query = "SELECT t.topic_name, s.subject_name, t.target_date FROM topics t " +
                       "JOIN subjects s ON t.subject_id = s.subject_id " +
                       "WHERE s.user_id = ? AND t.target_date BETWEEN ? AND ?";

        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, userId);
            ps.setString(2, today.toString());
            ps.setString(3, nextWeek.toString());

            ResultSet rs = ps.executeQuery();
            System.out.println("\n=== Upcoming Deadlines (Next 7 Days) ===");

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("Subject: " + rs.getString("subject_name") +
                                   " | Topic: " + rs.getString("topic_name") +
                                   " | Target Date: " + rs.getDate("target_date"));
            }

            if (!found) System.out.println("No upcoming deadlines.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
