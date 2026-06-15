package pl.projekt.ui;

import pl.projekt.model.Student;
import pl.projekt.database.StudentRepository;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class RegistrationForm extends VBox {

    private TextField nameField     = new TextField();
    private TextField surnameField  = new TextField();
    private TextField indexField    = new TextField();
    private Button btnAdd           = new Button("Zarejestruj i zrób zdjęcia");
    private Label statusLabel       = new Label("Status: Gotowy");
    private ProgressBar progressBar = new ProgressBar(0);
    private StudentRepository studentRepo = new StudentRepository();
    private Camera cameraApp;

    public RegistrationForm(Camera camera) {
        this.cameraApp = camera;
        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.setPrefWidth(280);
        this.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 0 0 0 1;");

        // Stylizacja
        Label title = new Label("REJESTRACJA STUDENTA");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");

        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-cursor: hand;");

        progressBar.setMaxWidth(Double.MAX_VALUE);

        // Akcja przycisku
        btnAdd.setOnAction(e -> handleRegistration());

        this.getChildren().addAll(
            title,
            new Label("Imię:"), nameField,
            new Label("Nazwisko:"), surnameField,
            new Label("Indeks:"), indexField,
            new Separator(),
            btnAdd, statusLabel, progressBar
        );
    }

    private void handleRegistration() {
        String name    = nameField.getText();
        String surname = surnameField.getText();
        String index   = indexField.getText();

        // 1. Walidacja pól
        if (index.isEmpty() || name.isEmpty() || surname.isEmpty()) {
            statusLabel.setText("BŁĄD: Wypełnij wszystkie pola!");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // 2. Sprawdzenie czy indeks istnieje
        if (studentRepo.existsByIndex(index)) {
            statusLabel.setText("BŁĄD: Student o indeksie " + index + " już istnieje!");
            statusLabel.setStyle("-fx-text-fill: red;");
            indexField.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
            return;
        } else {
            // Reset stylu, jeśli wcześniej był błąd
            indexField.setStyle("");
        }

        Student newStudent = new Student(index, name, surname);

        // 3. Uruchomienie sesji nagrywania twarzy przez FaceRecorder
        cameraApp.getFaceRecorder().startSession(newStudent, (progress, message) -> {
            Platform.runLater(() -> {
                progressBar.setProgress(progress);
                if (progress >= 1.0) {
                    statusLabel.setText("Status: Zakończono i zapisano w SQL!");
                    clearFields();
                } else {
                    statusLabel.setText("Status: " + message);
                }
            });
        });
    }

    private void clearFields() {
        nameField.clear();
        surnameField.clear();
        indexField.clear();
        
        // Resetowanie paska postępu i statusu po 2 sekundach
        javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2));
        delay.setOnFinished(e -> {
            progressBar.setProgress(0);
            statusLabel.setText("Status: Gotowy");
        });
        delay.play();
    }
}
