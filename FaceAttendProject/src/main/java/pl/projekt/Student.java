package pl.projekt;

public class Student {
    private int id;              // Techniczne ID (SQL)
    private String studentIndex; // Numer indeksu (OpenCV Folder Name)
    private String name;
    private String surname;

    // Konstruktor do rejestracji
    public Student(String studentIndex, String name, String surname) {
        this.studentIndex = studentIndex;
        this.name = name;
        this.surname = surname;
    }

    // Konstruktor dla bazy danych (pobieranie danych)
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
    public void setName(String name) { this.name = name; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    @Override
    public String toString() {
        return "[" + studentIndex + "] " + name + " " + surname;
    }
}