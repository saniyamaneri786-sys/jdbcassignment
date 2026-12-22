import java.sql.*;
import java.util.Scanner;

public class JdbcCrudApp {
    static final String URL = "jdbc:mysql://localhost:3306/college_db";
    static final String USER = "root";
    static final String PASS = "root";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            while (true) {
                System.out.println("\n--- JDBC CRUD MENU ---");
                System.out.println("1. Create (Insert Student)");
                System.out.println("2. Read (View All Students)");
                System.out.println("3. Update Student");
                System.out.println("4. Delete Student");
                System.out.println("5. Exit");
                System.out.print("Enter choice: ");
                int choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1:
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Course: ");
                        String course = sc.nextLine();
                        System.out.print("Enter Age: ");
                        int age = sc.nextInt();

                        String insertSql = "INSERT INTO students (name, course, age) VALUES (?, ?, ?)";
                        try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                            pstmt.setString(1, name);
                            pstmt.setString(2, course);
                            pstmt.setInt(3, age);
                            pstmt.executeUpdate();
                            System.out.println("Record inserted successfully.");
                        }
                        break;

                    case 2:
                        String selectSql = "SELECT * FROM students";
                        try (Statement stmt = conn.createStatement();
                             ResultSet rs = stmt.executeQuery(selectSql)) {
                            System.out.println("\nID | Name | Course | Age");
                            System.out.println("--------------------------");
                            while (rs.next()) {
                                System.out.printf("%d | %s | %s | %d%n",
                                        rs.getInt("id"),
                                        rs.getString("name"),
                                        rs.getString("course"),
                                        rs.getInt("age"));
                            }
                        }
                        break;

                    case 3:
                        System.out.print("Enter Student ID to update: ");
                        int updateId = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter New Course: ");
                        String newCourse = sc.nextLine();

                        String updateSql = "UPDATE students SET course = ? WHERE id = ?";
                        try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                            pstmt.setString(1, newCourse);
                            pstmt.setInt(2, updateId);
                            int rows = pstmt.executeUpdate();
                            System.out.println(rows > 0 ? "Record updated." : "ID not found.");
                        }
                        break;

                    case 4:
                        System.out.print("Enter Student ID to delete: ");
                        int deleteId = sc.nextInt();

                        String deleteSql = "DELETE FROM students WHERE id = ?";
                        try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                            pstmt.setInt(1, deleteId);
                            int rows = pstmt.executeUpdate();
                            System.out.println(rows > 0 ? "Record deleted." : "ID not found.");
                        }
                        break;

                    case 5:
                        System.out.println("Exiting...");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}