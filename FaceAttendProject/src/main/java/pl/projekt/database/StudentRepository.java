package pl.projekt.database;

import pl.projekt.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.File;

public class StudentRepository {

    // Metoda do pobierania wszystkich studentów z bazy, zwraca liste studentow
    public List<Student> findAll() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, student_index, name, surname FROM students";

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

    // Sprawdza czy w bazie istnieje rekord o podanym indeksie
    public boolean existsByIndex(String index) {
        String sql = "SELECT COUNT(*) FROM students WHERE student_index = ?";
        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
           
            pstmt.setString(1, index);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd sprawdzania indeksu: " + e.getMessage());
        }
        return false;
    }

    // Zwraca mapę <indeks_studenta (int), Student> – używane przez FaceRecognizer (LBPH)
    public Map<Integer, Student> findAllAsMap() {
        Map<Integer, Student> students = new HashMap<>();
        String query = "SELECT id, name, surname, student_index FROM students";
       
        try (Connection conn = DataBaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
           
            while (rs.next()) {
                Student s = new Student(
                    rs.getInt("id"),
                    rs.getString("student_index"),
                    rs.getString("name"),
                    rs.getString("surname")
                );
                try {
                    students.put(Integer.parseInt(s.getStudentIndex()), s);
                } catch (NumberFormatException ex) {
                    System.err.println("Błąd parsowania indeksu studenta: " + s.getStudentIndex());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    // Usuwa studenta z bazy oraz folder ze zdjęciami treningowymi
    public void deleteStudent(int id, String studentIndex) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            
            System.out.println("[DB] Uczeń o ID " + id + " został usunięty z bazy.");
            
            // Usuwanie folderu ze zdjęciami powiązanymi z tą twarzą
            File studentDir = new File("FaceAttendProject/data/training/" + studentIndex);
            if (studentDir.exists()) {
                File[] files = studentDir.listFiles();
                if (files != null) {
                    for (File f : files) f.delete();
                }
                studentDir.delete();
                System.out.println("[FILES] Folder twarzy dla indeksu " + studentIndex + " został usunięty.");
            }
            
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd podczas usuwania studenta: " + e.getMessage());
        }
    }

    public void updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, surname = ? WHERE id = ?";
        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getSurname());
            pstmt.setInt(3, student.getId());
            
            pstmt.executeUpdate();
            System.out.println("[DB] Zaktualizowano dane ucznia: " + student.getName() + " " + student.getSurname());
            
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd aktualizacji ucznia: " + e.getMessage());
        }
    }
}
