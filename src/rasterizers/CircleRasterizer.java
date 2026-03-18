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

        int x = 0;
        int y = radius;
        // Rozhodovací parametr algoritmu
        int p = 3 - 2 * radius;

        // Počítáme jen osminu kruhu (dokud se X a Y nepotkají)
        while (x <= y) {
            drawCirclePoints(cx, cy, x, y, color);

            if (p < 0) {
                p = p + 4 * x + 6;
            } else {
                p = p + 4 * (x - y) + 10;
                y--; // Posuneme se o pixel dolů
            }
            x++; // Posuneme se o pixel doprava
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
