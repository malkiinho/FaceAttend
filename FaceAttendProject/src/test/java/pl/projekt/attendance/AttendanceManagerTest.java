package pl.projekt.attendance;

import pl.projekt.model.Student;
import pl.projekt.database.AttendanceRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceManagerTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private Consumer<String> onAttendanceMarked;

    private AttendanceManager attendanceManager;

    @BeforeEach
    void setUp() {
        // Zwraca pustą listę obecnych z bazy
        when(attendanceRepository.getTodaysAttendanceIds()).thenReturn(Collections.emptyList());
        
        // Inicjujemy menedżera używając konstruktora wstrzykiwania zależności (DI)
        attendanceManager = new AttendanceManager(onAttendanceMarked, attendanceRepository);
    }

    @Test
    void shouldNotMarkAttendanceIfLessThan10Detections() {
        // given
        Student student = new Student(1, "123", "Jan", "Kowalski");
        List<Student> recognized = List.of(student);

        // when
        for (int i = 0; i < 9; i++) {
            attendanceManager.processDetections(recognized);
        }

        // then
        verify(attendanceRepository, never()).addAttendance(anyInt());
        verify(onAttendanceMarked, never()).accept(anyString());
        assertEquals(0, attendanceManager.getPresentCount());
    }

    @Test
    void shouldMarkAttendanceAfter10Detections() {
        // given
        Student student = new Student(1, "123", "Jan", "Kowalski");
        List<Student> recognized = List.of(student);

        // when
        for (int i = 0; i < 10; i++) {
            attendanceManager.processDetections(recognized);
        }

        // then
        verify(attendanceRepository, times(1)).addAttendance(1);
        
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(onAttendanceMarked, times(1)).accept(captor.capture());
        
        assertTrue(captor.getValue().contains("Jan Kowalski"));
        assertEquals(1, attendanceManager.getPresentCount());
    }

    @Test
    void shouldNotMarkTwiceInOneDay() {
        // given
        Student student = new Student(1, "123", "Jan", "Kowalski");
        List<Student> recognized = List.of(student);

        // when
        for (int i = 0; i < 25; i++) {
            attendanceManager.processDetections(recognized);
        }

        // then
        // Po dziesięciu razach powinien się wpisać RAZ, a przez następne pomijać
        verify(attendanceRepository, times(1)).addAttendance(1);
        verify(onAttendanceMarked, times(1)).accept(anyString());
        assertEquals(1, attendanceManager.getPresentCount());
    }

    @Test
    void shouldResetCounterIfStudentDisappears() {
        // given
        Student student = new Student(1, "123", "Jan", "Kowalski");
        List<Student> recognized = List.of(student);

        // when
        // Widzi go 5 razy
        for (int i = 0; i < 5; i++) {
            attendanceManager.processDetections(recognized);
        }
        
        // Klatka, gdzie go nie ma (zniknął z kadru)
        attendanceManager.processDetections(Collections.emptyList());
        
        // Znowu go widzi 5 razy
        for (int i = 0; i < 5; i++) {
            attendanceManager.processDetections(recognized);
        }

        // then
        // Łącznie był widziany 10 razy, ale ciągłość została zerwana – nie powinno zaliczyć
        verify(attendanceRepository, never()).addAttendance(1);
        assertEquals(0, attendanceManager.getPresentCount());
    }
    
    @Test
    void shouldClearCache() {
        // given
        Student student = new Student(1, "123", "Jan", "Kowalski");
        for (int i = 0; i < 10; i++) {
            attendanceManager.processDetections(List.of(student));
        }
        assertEquals(1, attendanceManager.getPresentCount());
        
        // when
        attendanceManager.clearCache();
        
        // then
        assertEquals(0, attendanceManager.getPresentCount());
    }
}
