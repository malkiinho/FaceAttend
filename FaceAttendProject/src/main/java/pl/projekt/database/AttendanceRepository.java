package pl.projekt.database;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class AttendanceRepository {

    // Metoda tworząca tabelę obecności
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

    // Metoda zapisująca nową obecność (max jedna na studenta na dzień)
    public void addAttendance(int studentId) {
        String checkSql  = "SELECT id FROM attendance WHERE student_id = ? AND DATE(arrival_time) = CURRENT_DATE";
        String insertSql = "INSERT INTO attendance (student_id) VALUES (?)";

        try (Connection conn = DataBaseConnection.connect()) {
            // 1. Sprawdzenie czy wpis już istnieje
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

    // Zwraca listę ID studentów zarejestrowanych dzisiaj
    public List<Integer> getTodaysAttendanceIds() {
        List<Integer> ids = new ArrayList<>();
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

    // Zwraca sformatowane wpisy obecności z dzisiaj do wyświetlenia w UI
    public List<String> getTodaysAttendanceLog() {
        List<String> log = new ArrayList<>();
        String sql = "SELECT s.name, s.surname, a.arrival_time " +
                     "FROM attendance a JOIN students s ON a.student_id = s.id " +
                     "WHERE DATE(a.arrival_time) = CURRENT_DATE " +
                     "ORDER BY a.arrival_time DESC";
        try (Connection conn = DataBaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("arrival_time");
                String time = new SimpleDateFormat("HH:mm:ss").format(ts);
                String entry = "✅ " + rs.getString("name") + " " + rs.getString("surname") + " (" + time + ")";
                log.add(entry);
            }
        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd pobierania logów obecności: " + e.getMessage());
        }
        return log;
    }
}
