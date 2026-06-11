package pl.projekt.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudentTest {

    @Test
    void shouldFormatToStringProperly() {
        // given
        Student student = new Student(1, "12345", "Jan", "Kowalski");

        // when
        String result = student.toString();

        // then
        assertEquals("[12345] Jan Kowalski", result);
    }

    @Test
    void shouldCreateStudentForDatabase() {
        // given
        Student student = new Student(1, "12345", "Jan", "Kowalski");

        // then
        assertEquals(1, student.getId());
        assertEquals("12345", student.getStudentIndex());
        assertEquals("Jan", student.getName());
        assertEquals("Kowalski", student.getSurname());
    }

    @Test
    void shouldCreateStudentForRegistration() {
        // given
        Student student = new Student("12345", "Jan", "Kowalski");

        // then
        assertEquals("12345", student.getStudentIndex());
        assertEquals("Jan", student.getName());
        assertEquals("Kowalski", student.getSurname());
    }
}
