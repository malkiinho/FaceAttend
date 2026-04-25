package pl.projekt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {

// Metoda do pobierania wszystkich studentów z bazy, zwraca liste studentow
    public List<Student> findAll() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, surname FROM students";

        try (Connection conn = DataBaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(new Student(
                    rs.getInt("id"),
                    rs.getString("student_index"),
                    rs.getString("name"),
                    rs.getString("surname")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Błąd podczas pobierania studentów: " + e.getMessage());
        }
        return students;
    }

// Metoda do dodawania nowego studenta do tabeli students
    public void add(Student student) {
        String sql = "INSERT INTO students (student_index, name, surname) VALUES (?, ?, ?)";

        try (Connection conn = DataBaseConnection.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, student.getStudentIndex());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getSurname());
            
            pstmt.executeUpdate();

            // Pobieramy techniczne ID wygenerowane przez AUTO_INCREMENT
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    student.setId(generatedKeys.getInt(1));
                }
            }
            System.out.println("[DB] Zarejestrowano: " + student.getName() + " (Indeks: " + student.getStudentIndex() + ")");

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("[BŁĄD] Student z indeksem " + student.getStudentIndex() + " już istnieje!");
            } else {
                System.err.println("[DB Error] " + e.getMessage());
            }
        }
    }


// Metoda tworząca tabelę, jeśli nie istnieje (przydatne na start)
    public void initTable() {
        String sql = "CREATE TABLE IF NOT EXISTS students ("
                + " id INT AUTO_INCREMENT PRIMARY KEY,"
                + " student_index VARCHAR(20) UNIQUE NOT NULL,"
                + " name VARCHAR(255) NOT NULL,"
                + " surname VARCHAR(255) NOT NULL,"
                + " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";

        try (Connection conn = DataBaseConnection.connect();
            Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Tabela students jest gotowa.");
        } catch (SQLException e) {
            System.out.println("Błąd podczas inicjalizacji tabeli: " + e.getMessage());
        }
    }


// usuwa dane z obu tablic 
    public void clearAllData() {
        // Kolejność ma znaczenie! Najpierw usuwamy obecności, potem studentów.
        String deleteAttendance = "DELETE FROM attendance";
        String deleteStudents = "DELETE FROM students";
        // Resetowanie licznika ID (AUTO_INCREMENT) z powrotem do 1
        String resetAiStudents = "ALTER TABLE students AUTO_INCREMENT = 1";
        String resetAiAttendance = "ALTER TABLE attendance AUTO_INCREMENT = 1";

        try (Connection conn = DataBaseConnection.connect();
            Statement stmt = conn.createStatement()) {
            
            // Wykonujemy zapytania po kolei
            stmt.executeUpdate(deleteAttendance);
            stmt.executeUpdate(deleteStudents);
            
            // Opcjonalnie resetujemy liczniki ID
            stmt.executeUpdate(resetAiStudents);
            stmt.executeUpdate(resetAiAttendance);

            System.out.println("[DB] Obie tabele zostały wyczyszczone, liczniki ID zresetowane.");

        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd podczas czyszczenia tabel: " + e.getMessage());
        }
    }
}
