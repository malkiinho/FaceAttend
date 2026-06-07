package pl.projekt;

import org.opencv.core.Mat;
import org.opencv.core.MatOfRect;
import org.opencv.core.Rect;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class FaceRecorder {
    private final SavePhotosService savePhoto = new SavePhotosService();
    private final FaceRecognizer faceRecognizer;
    private final StudentRepository studentRepo;
    private Student currentStudent;
    private int photosToTake = 0;
    private int totalPhotos = 30; // ilosc zdjec do zrobienia
    private long lastPhotoTime = 0; // ostatni czas zrobienia zdjecia do rate-limitu

// Callback do aktualizacji GUI (paska postępu)
    private BiConsumer<Double, String> progressCallback;

    public FaceRecorder(StudentRepository studentRepo, FaceRecognizer faceRecognizer) {
        this.studentRepo = studentRepo;
        this.faceRecognizer = faceRecognizer;
    }

// student - student wprowadzony w RegistrationForm
    public void startSession(Student student, BiConsumer<Double, String> onProgress) {
        this.currentStudent = student;
        this.photosToTake = totalPhotos;
        this.progressCallback = onProgress;
        this.lastPhotoTime = 0;
    }

    /**

     * robi okreslona ilosc zdjec za pomoca SavePhotosService, a na koncu wywoluje metode add() z StudentRepository

     */
    public void process(Mat frame, MatOfRect faces) {
    // Sprawdzamy czy nagrywanie trwa i czy w ogóle są jakieś twarze
        if (photosToTake > 0 && !faces.empty()) {
        // 1. Filtrujemy listę: zostawiamy tylko twarze, których NIE MA w bazie
            List<Rect> unknownFaces = new ArrayList<>();

            for (Rect rect : faces.toArray()) {
                Mat faceROI = frame.submat(rect);
                int id = faceRecognizer.predict(faceROI); // Sprawdzamy czy znamy tę twarz

                faceROI.release();

                if (id == -1) { // -1 oznacza twarz nieznaną
                    unknownFaces.add(rect);
                }
            }

        // 2. Jeśli nie ma żadnych nowych twarzy, nic nie rób
            if (unknownFaces.isEmpty()) return;

        // 3. Z nieznanych twarzy wybierz największą (najbliższą)
            Rect bestRect = findLargestInList(unknownFaces);

        // 3. Sprawdzamy czas (opóźnienie między zdjęciami 200ms)
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastPhotoTime < 200) {
                return;
            }
            lastPhotoTime = currentTime;

            if (bestRect != null) {
            // 2. Wycinamy tylko tę wybraną twarz
                Mat faceROI = frame.submat(bestRect);

            // 3. Zapisujemy zdjęcie
                savePhoto.saveFace(faceROI, currentStudent.getStudentIndex(), photosToTake);

            // 4. Aktualizacja postępu i powiadomień
                photosToTake--;
                if (progressCallback != null) {
                    double progress = (double) (totalPhotos - photosToTake) / totalPhotos;
                    String message = "Patrz prosto w kamerę...";
                    if (photosToTake <= 20 && photosToTake > 10) {
                        message = "Lekko obróć głowę w LEWO...";
                    } else if (photosToTake <= 10 && photosToTake > 0) {
                        message = "Lekko obróć głowę w PRAWO...";
                    }
                    progressCallback.accept(progress, message);
                }
    
            // 5. Finalizacja w bazie po 15 zdjęciach
                if (photosToTake == 0) {
                    studentRepo.add(currentStudent);
                    new FaceTrainer().trainModel(); // od razu trenujemy model po dodaniu nowej twarzy
                    faceRecognizer.loadModel(); //odswiezamy modul rozpoznawania studentow
//
                    faceRecognizer.refreshStudentCache();
//
                    System.out.println("[RECORDER] Rejestracja zakończona dla: " + currentStudent.getName());
                }
                faceROI.release();
            }
        }
    }

/**

 * Pomocnicza metoda szukająca największego prostokąta (najbliższej twarzy)

 */
    private Rect findLargestInList(List<Rect> faces) {
        Rect largest = null;
        for (Rect rect : faces) {
            if (largest == null || rect.width > largest.width) {
                largest = rect;
            }
        }
        return largest;
    }
}

/*

public void process(Mat frame, MatOfRect faces) {
    // Sprawdzamy czy nagrywanie trwa i czy w ogóle są jakieś twarze
        if (photosToTake > 0 && !faces.empty()) {

            // 1. Filtrujemy listę: zostawiamy tylko twarze, których NIE MA w bazie
            List<Rect> unknownFaces = new ArrayList<>();
            for (Rect rect : faces.toArray()) {
                Mat faceROI = frame.submat(rect);
                int id = faceRecognizer.predict(faceROI); // Sprawdzamy czy znamy tę twarz
                faceROI.release();

                if (id == -1) { // -1 oznacza twarz nieznaną
                    unknownFaces.add(rect);
                }
            }

            // 2. Jeśli nie ma żadnych nowych twarzy, nic nie rób
            if (unknownFaces.isEmpty()) return;

            // 3. Z nieznanych twarzy wybierz największą (najbliższą)
            Rect bestRect = findLargestInList(unknownFaces);
            
            if (bestRect != null) {
                // 2. Wycinamy tylko tę wybraną twarz
                Mat faceROI = frame.submat(bestRect);

                // 3. Zapisujemy zdjęcie
                //savePhoto.saveFace(faceROI, currentStudent.getStudentIndex(), photosToTake);
                savePhoto.saveFace(faceROI, currentStudent.getId(), photosToTake);

                // 4. Aktualizacja postępu
                photosToTake--;
                if (progressCallback != null) {
                    double progress = (double) (totalPhotos - photosToTake) / totalPhotos;
                    progressCallback.accept(progress);
                }

                // 5. Finalizacja w bazie po 15 zdjęciach
                if (photosToTake == 0) {
                    //zmiana
                  //  studentRepo.add(currentStudent);
                    new FaceTrainer().trainModel(); // od razu trenujemy model po dodaniu nowej twarzy
                    faceRecognizer.loadModel(); //odswiezamy modul rozpoznawania studentow
//
                    faceRecognizer.refreshStudentCache();
//
                    System.out.println("[RECORDER] Rejestracja zakończona dla: " + currentStudent.getName());
                }

                faceROI.release();
            }
        }
    }

*/