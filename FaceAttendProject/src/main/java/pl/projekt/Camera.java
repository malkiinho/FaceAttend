package pl.projekt;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tab;

import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.core.MatOfRect;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;

import java.io.ByteArrayInputStream;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Camera extends Application {

// Podstawowe elementy wideo
    private VideoCapture capture;
    private ScheduledExecutorService timer;
    private ImageView view = new ImageView();

// Moduły logiczne (Twoje osobne klasy)
    private FaceDetector faceDetector;
    private FaceRecorder faceRecorder;
    private RegistrationForm registrationForm;
    private FaceRecognizer faceRecognizer;
    private FaceVisualizer faceVisualizer;
    private StudentRepository studentRepo;
    private AttendanceManager attendanceManager;
    private StatisticsPanel statsPanel;

// UI
    private ListView<String> attendanceList = new ListView<>();
    private ObservableList<String> attendanceItems = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {

    // 1. Inicjalizacja bazy danych
        this.studentRepo = new StudentRepository();
        this.studentRepo.initTable();

// 2. Inicjalizacja modułów logicznych
    // FaceDetector nie potrzebuje bazy, tylko algorytmów
        this.faceDetector = new FaceDetector();

    //FaceRecognizerService
        this.faceRecognizer = new FaceRecognizer();

    // FaceRecorder MUSI dostać repozytorium, by móc zapisać studenta na końcu sesji
        this.faceRecorder = new FaceRecorder(studentRepo, faceRecognizer);

    // RegistrationForm dostaje 'this' (kamerę) oraz repozytorium (do sprawdzania indeksu)
        this.registrationForm = new RegistrationForm(this);
        this.faceVisualizer = new FaceVisualizer();

    // Menedżer obecności aktualizujący listę na GUI
        attendanceList.setItems(attendanceItems);
        this.attendanceManager = new AttendanceManager(message -> {
            Platform.runLater(() -> {
                attendanceItems.add(0, message);
                if (statsPanel != null) {
                    statsPanel.refreshChart();
                }
            });
        });

        // Załaduj dzisiejsze logi z bazy do listy przy starcie
        java.util.List<String> todaysLog = attendanceManager.getAttendanceRepo().getTodaysAttendanceLog();
        attendanceItems.addAll(todaysLog);

    // 3. Budowa interfejsu (BorderPane)
        BorderPane root = new BorderPane();

    // Środek: Podgląd kamery
        view.setPreserveRatio(true);
        view.setFitWidth(600);
        StackPane cameraPane = new StackPane(view);
        cameraPane.setStyle("-fx-background-color: #2c3e50;");
        root.setCenter(cameraPane);

    // Prawa strona: Zakładki
        TabPane rightTabs = new TabPane();
        Tab tabReg = new Tab("Rejestracja", registrationForm);
        tabReg.setClosable(false);
        
        StudentManagerPanel managerPanel = new StudentManagerPanel(this, studentRepo);
        Tab tabMgr = new Tab("Zarządzanie", managerPanel);
        tabMgr.setClosable(false);
        
        rightTabs.getTabs().addAll(tabReg, tabMgr);
        root.setRight(rightTabs);

    // Lewa strona: Lista obecności
        VBox leftPane = new VBox(10);
        leftPane.setPadding(new javafx.geometry.Insets(10));
        leftPane.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 0 1 0 0;");
        Label listTitle = new Label("Dzisiejsze obecności");
        listTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");
        attendanceList.setPrefWidth(250);
        
        javafx.scene.control.Button btnClearAttendance = new javafx.scene.control.Button("Wyczyść dzisiejsze obecności");
        btnClearAttendance.setMaxWidth(Double.MAX_VALUE);
        btnClearAttendance.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-cursor: hand;");
        btnClearAttendance.setOnAction(e -> {
            attendanceManager.getAttendanceRepo().clearTodaysAttendance();
            attendanceManager.clearCache();
            attendanceItems.clear();
            if (statsPanel != null) statsPanel.refreshChart();
        });

        statsPanel = new StatisticsPanel(studentRepo, attendanceManager);

        leftPane.getChildren().addAll(listTitle, attendanceList, btnClearAttendance, statsPanel);
        root.setLeft(leftPane);

    // 4. Konfiguracja i wyświetlenie okna
        Scene scene = new Scene(root, 1150, 600);

        stage.setScene(scene);
        stage.setTitle("FaceAttend - System Zarządzania Obecnością");

        // Ważne: zamykanie wątków przy zamknięciu okna
        stage.setOnCloseRequest(e -> stop());
        stage.show();

        // 5. Uruchomienie strumienia wideo
        startCamera();
    }

    private void startCamera() {
        capture = new VideoCapture(0); // 0 to domyślna kamera

        if (capture.isOpened()) {
        // Timer uruchamia metodę grabFrame co 33ms (~30 FPS)
            timer = Executors.newSingleThreadScheduledExecutor();
            timer.scheduleAtFixedRate(this::grabFrame, 0, 33, TimeUnit.MILLISECONDS);
            System.out.println("Kamera uruchomiona.");
        } else {
            System.err.println("Nie można otworzyć kamery!");
        }
    }

    private void grabFrame() {
        Mat frame = new Mat();

        try {
            if (capture.read(frame) && !frame.empty()) {
             // KROK 1: Wykrywanie twarzy (zwraca listę znalezionych pozycji)
                MatOfRect faces = faceDetector.detectFaces(frame);

            // KROK 2: Przetworzenie przez Recorder
                // (On sam sprawdza czy trwa sesja i czy zapisać zdjęcie)
                faceRecorder.process(frame, faces);

        // 3. RYSOWANIE I REPOZNAWANIE (FaceProcessor)
        // Ta klasa sama "poprosi" recognizera o sprawdzenie twarzy
                java.util.List<Student> recognized = faceVisualizer.processFrame(frame, faces, faceRecognizer);

        // 3.5. AKTUALIZACJA OBECNOŚCI
                attendanceManager.processDetections(recognized);

                // KROK 4: Konwersja Mat -> Image i wyświetlenie w GUI
                Image imageToShow = mat2Image(frame);
                Platform.runLater(() -> view.setImage(imageToShow));

                // Zwolnienie pamięci obiektu faces
                faces.release();
            }

        } catch (Exception e) {
            System.err.println("Błąd podczas przetwarzania klatki: " + e.getMessage());
        } finally {
            // Bardzo ważne: zwalniamy klatkę z pamięci natywnej
            frame.release();
        }
    }

    /**
     * Konwertuje macierz OpenCV (Mat) na format zrozumiały dla JavaFX (Image)
     */
    private Image mat2Image(Mat frame) {
        MatOfByte buffer = new MatOfByte();
    // Używamy .jpg dla lepszej wydajności transmisji wideo
        Imgcodecs.imencode(".jpg", frame, buffer);
        return new Image(new ByteArrayInputStream(buffer.toArray()));
    }

    /**
     * Getter pozwalający formularzowi na dostęp do rekordera
     */
    public FaceRecorder getFaceRecorder() {
        return faceRecorder;
    }

    /**
     * Getter pozwalający panelom na dostęp do rozpoznawacza
     */
    public FaceRecognizer getFaceRecognizer() {
        return faceRecognizer;
    }

    @Override
    public void stop() {
        System.out.println("Zamykanie aplikacji...");

        if (timer != null && !timer.isShutdown()) {
            timer.shutdown();
        }

        if (capture != null && capture.isOpened()) {
            capture.release();
        }
    }
}