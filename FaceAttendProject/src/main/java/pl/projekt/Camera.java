package pl.projekt;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import nu.pattern.OpenCV;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

import java.io.ByteArrayInputStream;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Camera extends Application {

    private VideoCapture capture;
    private ScheduledExecutorService timer;
    private ImageView currentFrame;

    @Override
    public void start(Stage primaryStage) {
        // Ładowanie bibliotek natywnych OpenCV
        OpenCV.loadLocally();

        // Przygotowanie elementu do wyświetlania obrazu
        currentFrame = new ImageView();
        currentFrame.setPreserveRatio(true);

        BorderPane root = new BorderPane(currentFrame);
        Scene scene = new Scene(root, 800, 600);

        primaryStage.setTitle("FaceAttend - Podgląd Kamery");
        primaryStage.setScene(scene);

        // Zwalnianie zasobów przy zamknięciu okna krzyżykiem
        primaryStage.setOnCloseRequest(event -> stop());

        primaryStage.show();

        // Start przechwytywania
        startCamera();
    }

    private void startCamera() {
        capture = new VideoCapture();
        boolean isCameraFound = false;

        // Szukamy działającej kamery na indeksach 0, 1, 2 (0 - domyślna kamera)
        for (int i = 0; i < 3; i++) {
            System.out.println("Próba otwarcia kamery z indeksem: " + i + " (Silnik: MSMF)");
            capture.open(i, Videoio.CAP_MSMF);

            if (!capture.isOpened()) {
                System.out.println("Próba otwarcia kamery z indeksem: " + i + " (Silnik: DSHOW)");
                capture.open(i, Videoio.CAP_DSHOW);
            }

            if (capture.isOpened()) {
                System.out.println("SUKCES! Otwarto kamerę na indeksie: " + i);
                isCameraFound = true;
                break;
            }
        }

        if (isCameraFound) {
            // Tworzymy zadanie pobierające klatki z kamery
            Runnable frameGrabber = () -> {
                Mat frame = new Mat();
                if (capture.read(frame)) {
                    if (!frame.empty()) {
                        // Konwersja formatu OpenCV (Mat) na format JavaFX (Image)
                        Image imageToShow = mat2Image(frame);

                        // Aktualizacja UI musi odbywać się w wątku JavaFX
                        Platform.runLater(() -> currentFrame.setImage(imageToShow));
                    }
                }
            };

            // Uruchamiamy pobieranie klatek (60 FPS -> ok. 33ms)
            timer = Executors.newSingleThreadScheduledExecutor();
            timer.scheduleAtFixedRate(frameGrabber, 0, 60, TimeUnit.MILLISECONDS);
        } else {
            System.err.println("BŁĄD: Nie można otworzyć żadnej kamery. Upewnij się, że nie jest fizycznie zablokowana lub zajęta przez inny program!");
        }
    }

    private Image mat2Image(Mat frame) {
        MatOfByte buffer = new MatOfByte();

        // Kodowanie klatki do formatu PNG w pamięci
        Imgcodecs.imencode(".png", frame, buffer);
        return new Image(new ByteArrayInputStream(buffer.toArray()));
    }

    @Override
    public void stop() {
        // Metoda wywoływana przy zamykaniu aplikacji (chroni przed zablokowaniem kamery w systemie)
        if (timer != null && !timer.isShutdown()) {
            timer.shutdown();
        }
        if (capture != null && capture.isOpened()) {
            capture.release();
        }
    }
}