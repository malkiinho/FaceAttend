package pl.projekt;
import javafx.application.Application;

public class Main {
    public static void main(String[] args) {

        StudentRepository studentRepo = new StudentRepository();
        AttendanceRepository attendanceRepo = new AttendanceRepository();

        // Inicjalizacja (tylko za pierwszym razem)
        studentRepo.initTable();
        attendanceRepo.initTable();
       
        studentRepo.clearAllData();

        //  Dodajemy studenta i pobieramy jego ID
        Student s1 = new Student("3333", "Pawel", "Brozek");
        studentRepo.add(s1);

        attendanceRepo.addAttendance(s1.getId());
            
        // Próba ponownego dodania (zablokowana przez INTERVAL 5 MINUTES)
        attendanceRepo.addAttendance(s1.getId());


        System.out.println("Inicjalizacja systemu FaceAttend...");
        // Uruchomienie aplikacji JavaFX z klasą CameraApp
        Application.launch(Camera.class, args);
    } 


}
