package pl.projekt;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.objdetect.Objdetect;

public class FaceDetector {
    private CascadeClassifier faceCascade;

    public FaceDetector() {
        this.faceCascade = new CascadeClassifier();
        String path = "FaceAttendProject/src/main/resources/haarcascade_frontalface_default.xml";

        if (!this.faceCascade.load(path)) {
            System.err.println("BŁĄD: Nie można wczytać klasyfikatora z: " + path);
        }
    }

    /**

     * Zwraca wszystkie twarze na obrazie

     */
    public MatOfRect detectFaces(Mat inputFrame) {

        Mat grayFrame = new Mat();
        MatOfRect faces = new MatOfRect();

        if (inputFrame.empty() || faceCascade.empty()) return faces;

    // Konwersja i optymalizacja
        Imgproc.cvtColor(inputFrame, grayFrame, Imgproc.COLOR_BGR2GRAY);
        Imgproc.equalizeHist(grayFrame, grayFrame);

    // Detekcja (skala 1.3 dla szybkości)
        int minFaceSize = Math.round(grayFrame.rows() * 0.15f);
        faceCascade.detectMultiScale(grayFrame, faces, 1.3, 3,
        Objdetect.CASCADE_SCALE_IMAGE, new Size(minFaceSize, minFaceSize), new Size());

        grayFrame.release();
        return faces;
    }
}