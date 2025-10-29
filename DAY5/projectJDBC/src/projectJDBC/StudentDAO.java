package projectJDBC;

import java.sql.*;
import java.util.regex.*;

public class StudentDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/studentdb";
    private static final String USER = "root";
    private static final String PASSWORD = "fish";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private boolean isValidEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.matches(regex, email);
    }

    // Add Student
    public void addStudent(String name, String email, int marks) {
        try (Connection con = getConnection()) {
            if (!isValidEmail(email)) throw new IllegalArgumentException("Invalid Email Format!");
            if (marks < 0 || marks > 100) throw new IllegalArgumentException("Marks must be between 0 and 100");

            String sql = "INSERT INTO students (name, email, marks) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, marks);
            ps.executeUpdate();
            System.out.println("✅ Student added successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // View Students
    public void viewStudents() {
        try (Connection con = getConnection()) {
            String sql = "SELECT * FROM students";
            ResultSet rs = con.createStatement().executeQuery(sql);
            while (rs.next()) {
                System.out.printf("ID: %d | Name: %s | Email: %s | Marks: %d%n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("email"), rs.getInt("marks"));
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // Search Student by ID
    public void searchStudentById(int id) {
        try (Connection con = getConnection()) {
            String sql = "SELECT * FROM students WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("🔎 " + new Student(
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getInt("marks")
                ));
            } else {
                System.out.println("❌ Student not found!");
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // Update Student
    public void updateStudent(int id, String name, String email, int marks) {
        try (Connection con = getConnection()) {
            if (!isValidEmail(email)) throw new IllegalArgumentException("Invalid Email Format!");
            if (marks < 0 || marks > 100) throw new IllegalArgumentException("Marks must be between 0 and 100");

            String sql = "UPDATE students SET name=?, email=?, marks=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, marks);
            ps.setInt(4, id);
            int updated = ps.executeUpdate();

            if (updated > 0) System.out.println("✅ Student updated successfully!");
            else System.out.println("❌ No student found with that ID.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // Delete Student
    public void deleteStudent(int id) {
        try (Connection con = getConnection()) {
            String sql = "DELETE FROM students WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            int deleted = ps.executeUpdate();

            if (deleted > 0) System.out.println("🗑️ Student deleted successfully!");
            else System.out.println("❌ Student not found!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}


