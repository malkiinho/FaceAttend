package pl.projekt;

import org.opencv.face.LBPHFaceRecognizer;
import org.opencv.imgproc.Imgproc;
import org.opencv.core.Mat;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

// klasa odpowiada za zwracanie indexu studenta jesli rozpozna twarz lub -1
public class FaceRecognizer {
    private LBPHFaceRecognizer recognizer;
    private boolean isModelLoaded = false;
    private final String modelPath = "FaceAttendProject/src/main/resources/model.xml";

// UPDATE 1
    private Map<Integer, Student> studentCache = new HashMap<>();
    private StudentRepository studentRepo = new StudentRepository();
//

    public FaceRecognizer() {
        // Tworzymy instancję algorytmu LBPH
        this.recognizer = LBPHFaceRecognizer.create();
        loadModel();

// UPDATE 1
        refreshStudentCache(); // Ładujemy dane z SQL na starcie
    }

//
    public void refreshStudentCache() {
        this.studentCache = studentRepo.findAllAsMap();
    // findAllAsMap powinno zwracać Map<Integer, String> gdzie klucz to ID z LBPH
        System.out.println("[RECOGNIZER] Cache studentów odświeżony.");

    }

    public String getStudentDisplayLabel(int predictedId) {
        if (predictedId == -1) return "Nieznany";
    // Pobieramy imię/indeks z naszej mapy w RAM, a nie z SQL bezpośrednio
        Student s = studentCache.get(predictedId);
        if (s != null) {
            return s.getName() + " (" + s.getStudentIndex() + ")";
        }
        return "Błąd ID: " + predictedId;
    }

    public Student getStudent(int predictedId) {
        return studentCache.get(predictedId);
    }
//

// Ładowanie wytrenowanego pliku XML
    public void loadModel() {
        File file = new File(modelPath);

        if (file.exists()) {
            this.recognizer = LBPHFaceRecognizer.create(); // Wymuszamy utworzenie nowej instancji żeby na pewno zapomnieć stare wagi
            this.recognizer.read(modelPath);
            isModelLoaded = true;
            System.out.println("[RECOGNIZER] Model załadowany pomyślnie.");
        } else {
            System.out.println("[RECOGNIZER] Brak modelu. Wymagany trening.");
            isModelLoaded = false;
        }
    }

    // Zwraca ID studenta lub -1, jeśli nie rozpoznano
     
    public int predict(Mat faceROI) {

        if (!isModelLoaded) return -1;

    // 1. Tworzymy nową macierz na obraz czarno-biały
        Mat grayFace = new Mat();
        Imgproc.cvtColor(faceROI, grayFace, Imgproc.COLOR_BGR2GRAY); //zmieniamy kolor na szary (dla algorytmu)

        int[] label = new int[1];
        double[] confidence = new double[1];

    // Konwersja do skali szarości
        Mat resizedFace = new Mat();
        Imgproc.resize(grayFace, resizedFace, new org.opencv.core.Size(100, 100)); // wymuszenie identycznego rozmiaru 100x100
        recognizer.predict(resizedFace, label, confidence);

    // Confidence w LBPH: im mniejszy wynik, tym większe podobieństwo.
        int predictedStudent = -1;
        if (confidence[0] < 75.0) {
            predictedStudent = label[0];
        }
        
        grayFace.release();
        resizedFace.release();
        
        return predictedStudent;  
    }
}