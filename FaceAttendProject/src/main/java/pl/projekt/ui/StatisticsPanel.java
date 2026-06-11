package pl.projekt.ui;

import pl.projekt.database.StudentRepository;
import pl.projekt.attendance.AttendanceManager;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.layout.VBox;

// Klasa odpowiadająca za wyświetlanie wykresu kołowego statystyk obecności
public class StatisticsPanel extends VBox {

    private PieChart pieChart;
    private PieChart.Data presentData;
    private PieChart.Data absentData;
    
    private StudentRepository studentRepo;
    private AttendanceManager attendanceManager;

    // Konstruktor inicjujący panel z wykresem
    public StatisticsPanel(StudentRepository studentRepo, AttendanceManager attendanceManager) {
        this.studentRepo = studentRepo;
        this.attendanceManager = attendanceManager;

        this.setSpacing(10);
        this.setPadding(new Insets(10));

        pieChart = new PieChart();
        pieChart.setTitle("Frekwencja");
        pieChart.setPrefHeight(250);
        pieChart.setLabelsVisible(true);

        presentData = new PieChart.Data("Obecni", 0);
        absentData  = new PieChart.Data("Nieobecni", 1);

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList(presentData, absentData);
        pieChart.setData(chartData);

        this.getChildren().add(pieChart);

        refreshChart();
    }

    // Odświeża dane na wykresie kołowym
    public void refreshChart() {
        Platform.runLater(() -> {
            int totalStudents = studentRepo.findAll().size();
            int presentCount  = attendanceManager.getPresentCount();
            int absentCount   = Math.max(0, totalStudents - presentCount);

            presentData.setPieValue(presentCount);
            absentData.setPieValue(absentCount);
            
            // Gdy nie ma żadnych studentów w bazie
            if (totalStudents == 0) {
                absentData.setPieValue(1); 
                absentData.setName("Brak w bazie");
                presentData.setName("");
            } else {
                presentData.setName("Obecni (" + presentCount + ")");
                absentData.setName("Nieobecni (" + absentCount + ")");
            }
        });
    }
}
