package pl.projekt.face;

import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import java.io.File;

// Zapis twarzy do plików – używane przez FaceRecorder
public class SavePhotosService {
    private static final String BASE_PATH = "FaceAttendProject/data/training/";

    // Przyjmuje zdjecie twarzy, index studenta i licznik, zapisuje jako JPG
    public void saveFace(Mat face, String index, int count) {
        File folder = new File(BASE_PATH + index);
        if (!folder.exists()) folder.mkdirs();

        // Zapisujemy jako JPG
        String fileName = String.format("%s%s/face_%d.jpg", BASE_PATH, index, count);
        Imgcodecs.imwrite(fileName, face);
    }
}
