package pl.projekt.ui;

import pl.projekt.model.Student;
import pl.projekt.database.StudentRepository;
import pl.projekt.face.FaceTrainer;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

// Panel boczny z zakładką "Zarządzanie" – umożliwia edycję (imienia/nazwiska)
// oraz usuwanie studentów z bazy i systemu.
public class StudentManagerPanel extends VBox {

    private TableView<Student> table;
    private ObservableList<Student> studentList;
    private StudentRepository studentRepo;
    private Camera camera;

    // Konstruktor inicjujący cały panel boczny oraz połączenia z bazą
    public StudentManagerPanel(Camera camera, StudentRepository studentRepo) {
        this.camera = camera;
        this.studentRepo = studentRepo;
        
        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 0 0 0 1;");
        this.setPrefWidth(350);

        Label title = new Label("ZARZĄDZANIE UCZNIAMI");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");

        // Konfiguracja tabeli
        table = new TableView<>();
        table.setEditable(true);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Kolumna Indeks (tylko do odczytu)
        TableColumn<Student, String> indexCol = new TableColumn<>("Indeks");
        indexCol.setCellValueFactory(new PropertyValueFactory<>("studentIndex"));
        
        // Kolumna Imię (edytowalna)
        TableColumn<Student, String> nameCol = new TableColumn<>("Imię");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        nameCol.setOnEditCommit(event -> {
            Student s = event.getRowValue();
            s.setName(event.getNewValue());
            studentRepo.updateStudent(s);
            camera.getFaceRecognizer().refreshStudentCache(); // Aktualizacja nazw na kamerze
        });

        // Kolumna Nazwisko (edytowalna)
        TableColumn<Student, String> surnameCol = new TableColumn<>("Nazwisko");
        surnameCol.setCellValueFactory(new PropertyValueFactory<>("surname"));
        surnameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        surnameCol.setOnEditCommit(event -> {
            Student s = event.getRowValue();
            s.setSurname(event.getNewValue());
            studentRepo.updateStudent(s);
            camera.getFaceRecognizer().refreshStudentCache(); // Aktualizacja nazw na kamerze
        });

        table.getColumns().addAll(indexCol, nameCol, surnameCol);

        // Przyciski akcji
        Button btnDelete = new Button("Usuń zaznaczonego");
        btnDelete.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> deleteSelected());

        Button btnRefresh = new Button("Odśwież tabelę");
        btnRefresh.setOnAction(e -> loadData());
        
        Label infoLabel = new Label("Wskazówka: Kliknij dwukrotnie w komórkę imienia lub nazwiska, aby edytować.");
        infoLabel.setWrapText(true);
        infoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");

        HBox btnBox = new HBox(10, btnRefresh, btnDelete);

        this.getChildren().addAll(title, table, btnBox, infoLabel);

        // Pierwsze ładowanie danych
        loadData();
    }

    // Ładuje aktualną listę studentów z bazy do tabeli
    public void loadData() {
        List<Student> dbStudents = studentRepo.findAll();
        studentList = FXCollections.observableArrayList(dbStudents);
        table.setItems(studentList);
    }

    // Usuwa zaznaczonego studenta z potwierdzeniem
    private void deleteSelected() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Potwierdzenie usunięcia");
            alert.setHeaderText("Usunąć ucznia " + selected.getName() + " " + selected.getSurname() + "?");
            alert.setContentText("Spowoduje to usunięcie z bazy, utratę zdjęć i przetrenowanie modelu na nowo.");
            
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    studentRepo.deleteStudent(selected.getId(), selected.getStudentIndex());
                    studentList.remove(selected);
                    
                    System.out.println("Retrenowanie po usunięciu...");
                    new FaceTrainer().trainModel();
                    camera.getFaceRecognizer().loadModel();
                }
            });
        }
    }
}
