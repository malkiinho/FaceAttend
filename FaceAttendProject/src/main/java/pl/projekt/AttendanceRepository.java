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

// Metoda do czyszczenia dzisiejszych obecności z bazy
    public void clearTodaysAttendance() {
        String sql = "DELETE FROM attendance WHERE DATE(arrival_time) = CURRENT_DATE";
        try (Connection conn = DataBaseConnection.connect();
             Statement stmt = conn.createStatement()) {
            int rowsAffected = stmt.executeUpdate(sql);
            System.out.println("[DB] Usunięto dzisiejsze obecności. Ilość rekordów: " + rowsAffected);
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd usuwania obecności: " + e.getMessage());
        }
    }

    public java.util.List<Integer> getTodaysAttendanceIds() {
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        String sql = "SELECT student_id FROM attendance WHERE DATE(arrival_time) = CURRENT_DATE";
        try (Connection conn = DataBaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getInt("student_id"));
            }
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd pobierania obecności z dzisiaj: " + e.getMessage());
        }
        return ids;
    }

    public java.util.List<String> getTodaysAttendanceLog() {
        java.util.List<String> log = new java.util.ArrayList<>();
        String sql = "SELECT s.name, s.surname, a.arrival_time " +
                     "FROM attendance a JOIN students s ON a.student_id = s.id " +
                     "WHERE DATE(a.arrival_time) = CURRENT_DATE " +
                     "ORDER BY a.arrival_time DESC";
        try (Connection conn = DataBaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                java.sql.Timestamp ts = rs.getTimestamp("arrival_time");
                String time = new java.text.SimpleDateFormat("HH:mm:ss").format(ts);
                String entry = "✅ " + rs.getString("name") + " " + rs.getString("surname") + " (" + time + ")";
                log.add(entry);
            }
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd pobierania logów obecności: " + e.getMessage());
        }
        return log;
    }
}