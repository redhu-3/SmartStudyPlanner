import auth.UserAuth;
import subject.SubjectManager;
import topic.TopicManager;
import subtopic.SubtopicManager;
import reportmanager.ReportManager;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UserAuth auth = new UserAuth();

        System.out.println("====================================");
        System.out.println("   Welcome to Smart Study Planner   ");
        System.out.println("====================================");

        while (true) {

            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid input!");
                continue;
            }

            if (choice == 1) {
                auth.register();
            }

            else if (choice == 2) {
                int userId = auth.login();

                if (userId == -1) {
                    System.out.println("Login failed!");
                    continue;
                }

                SubjectManager subjectManager = new SubjectManager();
                TopicManager topicManager = new TopicManager();
                SubtopicManager subtopicManager = new SubtopicManager();
                ReportManager reportManager = new ReportManager();

                boolean loggedIn = true;

                while (loggedIn) {
                    System.out.println("\n--- Main Menu ---");
                    System.out.println("1. Manage Subjects");
                    System.out.println("2. Manage Topics & Subtopics");
                    System.out.println("3. View Progress Report");
                    System.out.println("4. View Weak Areas / Deadlines");
                    System.out.println("5. Logout");
                    System.out.print("Choose: ");

                    int mainChoice;
                    try {
                        mainChoice = Integer.parseInt(sc.nextLine());
                    } catch (Exception e) {
                        System.out.println("Invalid input!");
                        continue;
                    }

                    switch (mainChoice) {

                        case 1:
                            subjectManager.subjectMenu(userId);
                            break;

                        case 2:
                            int subjectId = subjectManager.subjectMenu(userId);
                            if (subjectId != -1) {
                                int topicId = topicManager.topicMenu(subjectId);
                                if (topicId != -1) {
                                    subtopicManager.subtopicMenu(topicId);
                                }
                            }
                            break;

                        case 3:
                            reportManager.showProgressReport(userId);
                            break;

                        case 4:
                            reportManager.showWeakAreas(userId);
                            reportManager.showUpcomingDeadlines(userId);
                            break;

                        case 5:
                            System.out.println("Logged out successfully.");
                            loggedIn = false;
                            break;

                        default:
                            System.out.println("Invalid choice.");
                    }
                }
            }

            else if (choice == 3) {
                System.out.println("Thank you for using Smart Study Planner!");
                break;
            }

            else {
                System.out.println("Invalid option!");
            }
        }

        sc.close();
    }
}
