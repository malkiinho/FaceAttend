package pl.projekt;

import pl.projekt.ui.Camera;
import pl.projekt.database.StudentRepository;
import pl.projekt.database.AttendanceRepository;

import org.bytedeco.javacpp.Loader;
import org.bytedeco.opencv.opencv_java;

import javafx.application.Application;

public class Main {
    public static void main(String[] args) {

        Loader.load(opencv_java.class);

        // DataCleanupService.clearAllData();

        System.out.println("Inicjalizacja bazy danych...");
        new StudentRepository().initTable();
        new AttendanceRepository().initTable();

        System.out.println("Inicjalizacja systemu FaceAttend...");
        // Uruchomienie aplikacji JavaFX
        Application.launch(Camera.class, args);  
    } 
}
