package pl.projekt.face;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.FaceDetectorYN;

public class FaceDetector {
    private FaceDetectorYN faceDetector;

    public FaceDetector() {
        String path = "FaceAttendProject/src/main/resources/face_detection_yunet_2023mar.onnx";
        
        try {
            // YuNet wymaga inicjalizacji rozmiaru, uzywamy 320x320 domyslnie, zmieni sie w detectFaces
            this.faceDetector = FaceDetectorYN.create(path, "", new Size(320, 320), 0.9f, 0.3f, 5000);
            System.out.println("[FaceDetector] Model YuNet wczytany pomyslnie.");
        } catch (Exception e) {
            System.err.println("BŁĄD: Nie można wczytać modelu z: " + path);
            e.printStackTrace();
        }
    }

    // Zwraca wszystkie twarze na obrazie w formacie MatOfRect
    public MatOfRect detectFaces(Mat inputFrame) {
        MatOfRect facesRects = new MatOfRect();
        
        if (inputFrame.empty() || faceDetector == null) return facesRects;

        // YuNet przyjmuje klatke w formacie BGR (czyli bezposrednio z kamery)
        // Aktualizacja rozmiaru wejściowego sieci przed detekcją
        faceDetector.setInputSize(new Size(inputFrame.cols(), inputFrame.rows()));
        
        Mat faces = new Mat();
        faceDetector.detect(inputFrame, faces);
        
        // Zabezpieczenie przed pustym wynikiem
        if (faces.rows() > 0) {
            Rect[] rectArray = new Rect[faces.rows()];
            for (int i = 0; i < faces.rows(); i++) {
                // Kolumny 0-3 zawieraja: x, y, width, height (jako float)
                float[] data = new float[4];
                faces.get(i, 0, data); 
                
                int x = Math.round(data[0]);
                int y = Math.round(data[1]);
                int w = Math.round(data[2]);
                int h = Math.round(data[3]);
                
                // Zabezpieczenie rozmiaru klatki
                x = Math.max(0, x);
                y = Math.max(0, y);
                w = Math.min(inputFrame.cols() - x, w);
                h = Math.min(inputFrame.rows() - y, h);
                
                rectArray[i] = new Rect(x, y, w, h);
            }
            facesRects.fromArray(rectArray);
        }
        
        faces.release();
        return facesRects;
    }
}
