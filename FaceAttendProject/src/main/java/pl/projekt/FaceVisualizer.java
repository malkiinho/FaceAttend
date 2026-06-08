package pl.projekt;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import java.util.List;
import java.util.ArrayList;

public class FaceVisualizer {
    private static final Scalar COLOR_KNOWN = new Scalar(0, 255, 0);   // Zielony (BGR)
    private static final Scalar COLOR_UNKNOWN = new Scalar(0, 0, 255); // Czerwony (BGR)

    public List<Student> processFrame(Mat frame, MatOfRect faces, FaceRecognizer recognizer) {
        List<Student> recognizedInFrame = new ArrayList<>();

        if (faces.empty()) return recognizedInFrame;

        Rect[] facesArray = faces.toArray();

        for (Rect rect : facesArray) {
        // 1. Analiza (wycinamy i rozpoznajemy)
            Mat faceROI = frame.submat(rect);
            int studentIndex = recognizer.predict(faceROI);

            faceROI.release();

            Scalar color = (studentIndex != -1) ? COLOR_KNOWN : COLOR_UNKNOWN;

        // Pobieramy tekst do wyświetlenia z naszej mapy
            String labelToDisplay = recognizer.getStudentDisplayLabel(studentIndex);

        // Rysujemy na ekranie to, co przyszło z SQL (przez mapę)
            drawFaces(frame, rect, labelToDisplay, color);
            
            if (studentIndex != -1) {
                Student s = recognizer.getStudent(studentIndex);
                if (s != null) {
                    recognizedInFrame.add(s);
                }
            }
        }
        return recognizedInFrame;
    }

    // rysuje ramke wokol twarzy
    public void drawFaces(Mat frame, Rect rect, String label, Scalar color) {
        // Ramka wokół twarzy
        Imgproc.rectangle(frame, rect.tl(), rect.br(), color, 2);

        // Napis nad ramką
        Point position = new Point(rect.x, rect.y - 10);
        Imgproc.putText(frame, label, position, Imgproc.FONT_HERSHEY_SIMPLEX, 0.6, color, 2);
    }
}