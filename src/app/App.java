package app;

import javax.swing.*;
import java.awt.*;
import views.MainFrame;

public class App {
    public static void main(String[] args) {
        // Bezpečné spuštění grafického okna v Javě
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(1920, 1080);
            frame.setVisible(true);
        });
    }
}
