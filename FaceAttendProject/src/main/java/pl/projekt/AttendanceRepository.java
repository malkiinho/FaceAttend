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

        try {        
            Connection conn = DataBaseConnection.connect();
            Statement stmt = conn.createStatement();
            stmt.execute(sql);
            System.out.println("[DB] Tabela obecności jest gotowa.");

        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd inicjalizacji attendance: " + e.getMessage());
        }
    }

// Metoda zapisująca nową obecność
    public void addAttendance(int studentId) {
    // Sprawdzamy, czy student już dzisiaj "odbił" kartę
        String checkSql = "SELECT id FROM attendance WHERE student_id = ? " + "AND DATE(arrival_time) = CURRENT_DATE";

        String insertSql = "INSERT INTO attendance (student_id) VALUES (?)";

        try (Connection conn = DataBaseConnection.connect()) {
        // 1. Sprawdzenie
            try (PreparedStatement pstmtCheck = conn.prepareStatement(checkSql)) {
                pstmtCheck.setInt(1, studentId);
                ResultSet rs = pstmtCheck.executeQuery();

                if (rs.next()) {
                    // Już jest wpis na dzisiaj - nic nie robimy
                    return;
                }
            }

        // 2. Jeśli nie ma wpisu - dodajemy
            try (PreparedStatement pstmtInsert = conn.prepareStatement(insertSql)) {
                pstmtInsert.setInt(1, studentId);
                pstmtInsert.executeUpdate();
                System.out.println("[DB] Zarejestrowano pierwszą obecność dzisiaj dla ID: " + studentId);
            }
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd obecności: " + e.getMessage());
        }
    }
}