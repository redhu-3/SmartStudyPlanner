
package studystreakmanager;

import db.DBConnection;
import java.sql.*;
import java.time.LocalDate;

public class StudyStreakManager {

    // record activity (call this after login / study)
    public void recordActivity(int userId) {
        String query = "INSERT INTO study_activity(user_id, activity_date) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();

        } catch (SQLException e) {
            // ignore duplicate same-day activity
        }
    }

    // calculate streak
    public int calculateStreak(int userId) {
        String query = "SELECT DISTINCT activity_date FROM study_activity " +
                       "WHERE user_id = ? ORDER BY activity_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            LocalDate today = LocalDate.now();
            int streak = 0;

            while (rs.next()) {
                LocalDate date = rs.getDate("activity_date").toLocalDate();
                if (date.equals(today.minusDays(streak))) {
                    streak++;
                } else {
                    break;
                }
            }
            return streak;

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public void showStreak(int userId) {
        int streak = calculateStreak(userId);
        System.out.println("\n🔥 Study Streak: " + streak + " day(s)");
    }
}
