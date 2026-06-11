package pl.projekt.database;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DataCleanupService {

    // Stałe ścieżki
    private static final String TRAINING_PATH = "FaceAttendProject/data/training";
    private static final String MODEL_PATH     = "FaceAttendProject/src/main/resources/model.xml";

    // Główna metoda czyszcząca wszystko: DB, zdjęcia i model XML.
    public static void clearAllData() {
        System.out.println("[CLEANUP] Rozpoczynam procedurę pełnego resetu danych...");

        // 1. Czyszczenie Bazy Danych
        clearDatabase();
    
        // 2. Czyszczenie plików treningowych
        clearTrainingDirectory(TRAINING_PATH);

        // 3. Usuwanie modelu
        deleteModelFile();
        System.out.println("[CLEANUP] System został przywrócony do stanu fabrycznego.");
    }

    private static void clearDatabase() {
        String deleteAttendance  = "DELETE FROM attendance";
        String deleteStudents    = "DELETE FROM students";
        String resetAiStudents   = "ALTER TABLE students AUTO_INCREMENT = 1";
        String resetAiAttendance = "ALTER TABLE attendance AUTO_INCREMENT = 1";

        try (Connection conn = DataBaseConnection.connect();
             Statement stmt = conn.createStatement()) {

                stmt.executeUpdate(deleteAttendance);
                stmt.executeUpdate(deleteStudents);
                stmt.executeUpdate(resetAiStudents);
                stmt.executeUpdate(resetAiAttendance);

                System.out.println("[DB] Tabele wyczyszczone, liczniki AUTO_INCREMENT zresetowane.");

        } catch (SQLException e) {
            System.err.println("[DB Error] Błąd podczas czyszczenia SQL: " + e.getMessage());
        }
    }

    private static void deleteModelFile() {
        File modelFile = new File(MODEL_PATH);
        if (modelFile.exists()) {
            if (modelFile.delete()) {
                System.out.println("[FILES] Plik modelu został usunięty.");
            } else {
                System.err.println("[FILES] Nie udało się usunąć pliku modelu.");
            }
        }
    }

    private static void clearTrainingDirectory(String path) {
        File trainingDir = new File(path);
        if (!trainingDir.exists()) return;

        File[] folders = trainingDir.listFiles();

        if (folders != null) {
            for (File folder : folders) {
                if (folder.isDirectory()) {    
                    // Usuwamy pliki wewnątrz (zdjęcia)
                    File[] files = folder.listFiles();
                    if (files != null) {
                        for (File f : files) f.delete();
                    }
                    // Usuwamy folder studenta
                    folder.delete();
                }
            }
        }
    }
}
