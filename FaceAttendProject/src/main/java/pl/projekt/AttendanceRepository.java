package pl.projekt;

import java.sql.*;


public class AttendanceRepository {

    // Metoda tworząca tabelę obecności z kaskadowym usuwaniem
    public void initTable() {
        String sql = "CREATE TABLE IF NOT EXISTS attendance ("
                   + " id INT AUTO_INCREMENT PRIMARY KEY,"
                   + " student_id INT NOT NULL,"
                   + " arrival_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                   + " FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE"
                   + ");";

        try (Connection conn = DataBaseConnection.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("[DB] Tabela obecności jest gotowa.");
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd inicjalizacji attendance: " + e.getMessage());
        }
    }

    // Metoda zapisująca nową obecność
    public void addAttendance(int studentId) {
        // Sprawdzamy, czy student nie był już wpisany w ciągu ostatniej minuty (ochrona przed dublowaniem)
        if (isAlreadyMarkedRecently(studentId)) {
            System.out.println("[DB] Obecność dla ID " + studentId + " została już zapisana przed chwilą.");
            return;
        }

        String sql = "INSERT INTO attendance (student_id) VALUES (?)";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.executeUpdate();
            System.out.println("[DB] Zarejestrowano obecność dla studenta o ID: " + studentId);

        } catch (SQLException e) {
            System.err.println("[DB Error] Nie udało się zapisać obecności: " + e.getMessage());
        }
    }

    // Pomocnicza metoda: zapobiega wpisaniu wielu obecnosci, gdy kamera widzi twarz (co 5 minut)
    private boolean isAlreadyMarkedRecently(int studentId) {
    String sql = "SELECT COUNT(*) FROM attendance WHERE student_id = ? "
               + "AND arrival_time > NOW() - INTERVAL 5 MINUTE";
    
    try (Connection conn = DataBaseConnection.connect();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, studentId);
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            // Jeśli COUNT(*) > 0, oznacza to, że student był już zarejestrowany w ciągu ostatnich 5 min
            return rs.getInt(1) > 0;
        }
    } catch (SQLException e) {
        System.err.println("[DB Error] Błąd sprawdzania ostatniej obecności: " + e.getMessage());
    }
    return false;
}
}