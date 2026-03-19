package rasterizers;

import models.enums.LineStyle;
import models.shapes.Circle;
import rasters.Raster;

import java.awt.*;

public class CircleRasterizer implements Rasterizer<Circle>{
    private final Raster raster;

    public CircleRasterizer(Raster raster) {
        this.raster = raster;
    }

    @Override
    public void rasterize(Circle circle, LineStyle style, Color color, int thickness) {
        int cx = circle.getX();
        int cy = circle.getY();
        int radius = circle.getRadius();

        // 1. Spočítáme vnější a vnitřní hranici kružnice
        double rOut = radius + (thickness / 2.0);
        double rIn = radius - (thickness / 2.0);
        if (rIn < 0) rIn = 0; // Poloměr nesmí jít do mínusu

        // 2. Ohraničující čtverec: Jak daleko od středu musíme kontrolovat pixely
        int boundingBox = (int) Math.ceil(rOut);

        // 3. Projdeme všechny pixely v tomto čtverci
        for (int x = cx - boundingBox; x <= cx + boundingBox; x++) {
            for (int y = cy - boundingBox; y <= cy + boundingBox; y++) {

                // Kolik pixelů je to od středu na ose X a Y
                int dx = x - cx;
                int dy = y - cy;

                // Pythagoras: a^2 + b^2 = c^2 (výpočet přesné vzdálenosti od středu)
                double distance = Math.sqrt(dx * dx + dy * dy);

                // 4. Pokud je pixel mezi vnitřní a vnější hranicí, nakreslíme ho!
                if (distance >= rIn && distance <= rOut) {

                    // Tady zapisujete pixely
                    raster.setPixel(x, y, color.getRGB());
                }
            }
        }
    }

    // Pomocná metoda pro osmicestnou symetrii
    private void drawCirclePoints(int cx, int cy, int x, int y, Color color) {

        raster.setPixel(cx + x, cy + y, color.getRGB()); // 1. oktant
        raster.setPixel(cx - x, cy + y, color.getRGB()); // 2. oktant
        raster.setPixel(cx + x, cy - y, color.getRGB()); // 3. oktant
        raster.setPixel(cx - x, cy - y, color.getRGB()); // 4. oktant
        raster.setPixel(cx + y, cy + x, color.getRGB()); // 5. oktant
        raster.setPixel(cx - y, cy + x, color.getRGB()); // 6. oktant
        raster.setPixel(cx + y, cy - x, color.getRGB()); // 7. oktant
        raster.setPixel(cx - y, cy - x, color.getRGB()); // 8. oktant
    }
}
