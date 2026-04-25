package pl.projekt;

public class Student {
    private int id;             // Klucz techniczny (tylko dla SQL)
    private String studentIndex; // Klucz biznesowy (unikalny, dla ludzi i OpenCV)
    private String name;
    private String surname;

    // Konstruktor do rejestracji nowego studenta
    public Student(String studentIndex, String name, String surname) {
        this.studentIndex = studentIndex;
        this.name = name;
        this.surname = surname;
    }

    // Konstruktor używany przez bazę danych przy pobieraniu danych
    public Student(int id, String studentIndex, String name, String surname) {
        this.id = id;
        this.studentIndex = studentIndex;
        this.name = name;
        this.surname = surname;
    }

    // Gettery i Settery
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStudentIndex() { return studentIndex; }
    public String getName() { return name; }
    public String getSurname() { return surname; }

    @Override
    public String toString() {
        return "[" + studentIndex + "] " + name + " " + surname + " (System ID: " + id + ")";
    }
}