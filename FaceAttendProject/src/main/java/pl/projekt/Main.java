package pl.projekt;
import org.bytedeco.javacpp.Loader;
import org.bytedeco.opencv.opencv_java;

import javafx.application.Application;

public class Main {
    public static void main(String[] args) {

        Loader.load(opencv_java.class);

       // DataCleanupService.clearAllData();

        System.out.println("Inicjalizacja systemu FaceAttend...");
        // Uruchomienie aplikacji JavaFX z klasą CameraApp
        Application.launch(Camera.class, args);  
    } 
}
