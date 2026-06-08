package pl.projekt;

import org.opencv.core.Mat;
import org.opencv.core.MatOfInt;
import org.opencv.face.LBPHFaceRecognizer;
import org.opencv.imgcodecs.Imgcodecs;

import java.io.File;
import java.util.ArrayList;
import java.util.List;


public class FaceTrainer {
    public void trainModel() {
        File root = new File("FaceAttendProject/data/training");
        if (!root.exists() || root.listFiles() == null) {
            System.out.println("[TRAINER] Folder treningowy jest pusty!");
            return;
        }

        List<Mat> images = new ArrayList<>();
        List<Integer> labels = new ArrayList<>();

    // Przeszukujemy podfoldery (nazwy folderów to indeksy studentów)
        for (File studentDir : root.listFiles()) {
            if (studentDir.isDirectory()) {
                int studentIndex = Integer.parseInt(studentDir.getName());
                File[] photos = studentDir.listFiles();

                if (photos != null) {
                    for (File photo : photos) {
                    // Wczytujemy zdjęcie w skali szarości (wymóg LBPH)
                        Mat img = Imgcodecs.imread(photo.getAbsolutePath(), Imgcodecs.IMREAD_GRAYSCALE);

                        if (!img.empty()) {
                            Mat resizedImg = new Mat();
                            org.opencv.imgproc.Imgproc.resize(img, resizedImg, new org.opencv.core.Size(100, 100));
                            images.add(resizedImg);
                            labels.add(studentIndex);
                        }
                    }
                }
            }
        }

        if (images.isEmpty()) {
            System.out.println("[TRAINER] Nie znaleziono żadnych zdjęć do treningu.");
            
            // Zniszczenie starego modelu, skoro nie mamy w systemie żadnych twarzy
            File modelFile = new File("FaceAttendProject/src/main/resources/model.xml");
            if (modelFile.exists()) {
                if (modelFile.delete()) {
                    System.out.println("[TRAINER] Usunięto stary model (brak użytkowników).");
                }
            }
            return;
        }

    // Tworzymy macierz etykiet
        MatOfInt labelsMat = new MatOfInt();
        int[] labelsArray = labels.stream().mapToInt(i -> i).toArray();
        labelsMat.fromArray(labelsArray);

    // TRENOWANIE
        LBPHFaceRecognizer recognizer = LBPHFaceRecognizer.create();
        System.out.println("[TRAINER] Rozpoczynam trening na " + images.size() + " zdjęciach...");
        recognizer.train(images, labelsMat);

        
     //   File output = new File("data");

      //  if (!output.exists()) output.mkdir();

        recognizer.save("FaceAttendProject/src/main/resources/model.xml");
        System.out.println("[TRAINER] Trening zakończony! Model zapisany w resources/model.xml");
    }
}