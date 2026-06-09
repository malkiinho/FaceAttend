package pl.projekt;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Klasa odpowiedzialna za zarządzanie frekwencją w tle - zlicza pojawienia się 
// twarzy na kolejnych klatkach i po przekroczeniu progu rejestruje obecność.
public class AttendanceManager {
    private AttendanceRepository attendanceRepo = new AttendanceRepository();
    // kluczem jest ID z bazy danych
    private Set<Integer> alreadyMarkedToday = new HashSet<>();
    // Licznik udanych wykryć z rzędu dla każdego rozpoznanego ID z bazy
    private Map<Integer, Integer> detectionCounts = new HashMap<>();
    
    // Callback do GUI, gdy obecność zostanie dodana (zwraca pełne dane String np. imię i godzinę)
    private Consumer<String> onAttendanceMarked;

    // Konstruktor główny używany przez aplikację
    public AttendanceManager(Consumer<String> onAttendanceMarked) {
        this(onAttendanceMarked, new AttendanceRepository());
    }

    // Konstruktor używany do wstrzykiwania zależności (np. w testach)
    public AttendanceManager(Consumer<String> onAttendanceMarked, AttendanceRepository repo) {
        this.attendanceRepo = repo;
        this.onAttendanceMarked = onAttendanceMarked;
        List<Integer> todays = attendanceRepo.getTodaysAttendanceIds();
        alreadyMarkedToday.addAll(todays);
    }

    // Metoda zwracająca całkowitą ilość wpisanych dzisiaj studentów
    public int getPresentCount() {
        return alreadyMarkedToday.size();
    }

    // Wywoływane co każdą klatkę z listą studentów, których widać na ekranie i są rozpoznani!
    public void processDetections(List<Student> recognizedInFrame) {
        Set<Integer> currentFrameIds = new HashSet<>();

        // Zwiększamy liczniki dla osób w klatce
        for (Student s : recognizedInFrame) {
            int studentId = s.getId();
            currentFrameIds.add(studentId);

            if (alreadyMarkedToday.contains(studentId)) {
                continue; // Ten uczeń już był dzisiaj wpisany, pomijamy
            }

            int count = detectionCounts.getOrDefault(studentId, 0) + 1;
            detectionCounts.put(studentId, count);

            // Jeśli system zobaczył kogoś 10 razy z rzędu w krótkim czasie
            if (count >= 10) {
                // Rejestrujemy w SQL
                attendanceRepo.addAttendance(studentId);
                
                alreadyMarkedToday.add(studentId);
                
                // Formatujemy stringa do GUI (godzina wejścia)
                LocalTime now = LocalTime.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                String logMessage = "✅ " + s.getName() + " " + s.getSurname() + " (" + now.format(formatter) + ")";
                
                // Informujemy interfejs
                if (onAttendanceMarked != null) {
                    onAttendanceMarked.accept(logMessage);
                }
            }
        }

        // Usuwamy / zerujemy z mapy licznika wszystkich, których NIE MA w obecnej klatce
        detectionCounts.keySet().removeIf(id -> !currentFrameIds.contains(id));
    }

    // Czyszczenie pamięci podręcznej pozwalające na ponowną rejestrację po użyciu GUI
    public void clearCache() {
        alreadyMarkedToday.clear();
        detectionCounts.clear();
    }

    // Getter dostarczający referencję do repozytorium SQL obecności
    public AttendanceRepository getAttendanceRepo() {
        return attendanceRepo;
    }
}
