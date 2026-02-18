package progresscalculator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import db.DBConnection;

public class ProgressCalculator {

    // Calculate Subtopic → Topic Progress (%)
    public double calculateTopicProgress(int topicId) {
        String queryTotal = "SELECT COUNT(*) AS total FROM subtopics WHERE topic_id = ?";
        String queryCompleted = "SELECT COUNT(*) AS completed FROM subtopics WHERE topic_id = ? AND status = TRUE";

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return 0;

            PreparedStatement psTotal = conn.prepareStatement(queryTotal);
            psTotal.setInt(1, topicId);
            ResultSet rsTotal = psTotal.executeQuery();
            int total = 0;
            if (rsTotal.next()) total = rsTotal.getInt("total");

            if (total == 0) return 0;

            PreparedStatement psCompleted = conn.prepareStatement(queryCompleted);
            psCompleted.setInt(1, topicId);
            ResultSet rsCompleted = psCompleted.executeQuery();
            int completed = 0;
            if (rsCompleted.next()) completed = rsCompleted.getInt("completed");

            return (completed * 100.0) / total;

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Calculate Topic → Subject Progress (%)
    public double calculateSubjectProgress(int subjectId) {
        String queryTotal = "SELECT COUNT(*) AS total FROM topics WHERE subject_id = ?";
        String queryCompleted = "SELECT COUNT(*) AS completed FROM topics t " +
                "JOIN subtopics s ON t.topic_id = s.topic_id " +
                "WHERE t.subject_id = ? GROUP BY t.topic_id HAVING SUM(s.status) = COUNT(s.subtopic_id)";

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return 0;

            PreparedStatement psTotal = conn.prepareStatement(queryTotal);
            psTotal.setInt(1, subjectId);
            ResultSet rsTotal = psTotal.executeQuery();
            int totalTopics = 0;
            if (rsTotal.next()) totalTopics = rsTotal.getInt("total");

            if (totalTopics == 0) return 0;

            PreparedStatement psCompleted = conn.prepareStatement(queryCompleted);
            psCompleted.setInt(1, subjectId);
            ResultSet rsCompleted = psCompleted.executeQuery();

            int completedTopics = 0;
            while (rsCompleted.next()) completedTopics++;

            return (completedTopics * 100.0) / totalTopics;

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Overall User Progress (%)
    public double calculateUserProgress(int userId) {
        String querySubjects = "SELECT subject_id FROM subjects WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return 0;

            PreparedStatement ps = conn.prepareStatement(querySubjects);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            int totalSubjects = 0;
            double totalProgress = 0;

            while (rs.next()) {
                int subjectId = rs.getInt("subject_id");
                totalSubjects++;
                totalProgress += calculateSubjectProgress(subjectId);
            }

            if (totalSubjects == 0) return 0;
            return totalProgress / totalSubjects;

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
