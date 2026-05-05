package pl.projekt;

import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import java.io.File;

// zapis twarzy do plikow, uzywamy tego w klasie FaceRecorder
public class SavePhotosService{
    private static final String BASE_PATH = "FaceAttendProject/data/training/";
// przyjmuje zdjecie twarzy, index, licznik count i zapisuje zdjecia
    public void saveFace(Mat face, String index, int count) {
        File folder = new File(BASE_PATH + index);
        if (!folder.exists()) folder.mkdirs();

    // Zapisujemy jako JPG (szybciej)
        String fileName = String.format("%s%s/face_%d.jpg", BASE_PATH, index, count);
        Imgcodecs.imwrite(fileName, face);
    }
}
