package rasterizers;

import java.awt.*;
import models.shapes.Line;
import models.enums.LineStyle;
import rasters.Raster;

public class LineRasterizer implements Rasterizer<Line>{
    private final Raster raster;

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    @Override
    public void rasterize(Line line, LineStyle style, Color color, int thickness) {
        int x1 = line.getX1();
        int y1 = line.getY1();
        int x2 = line.getX2();
        int y2 = line.getY2();

        float dx = x2 - x1;
        float dy = y2 - y1;

        float steps = Math.max(Math.abs(dx), Math.abs(dy));

        float xIncrement = dx / steps;
        float yIncrement = dy / steps;

        float x = x1;
        float y = y1;

        for (int i = 0; i <= steps; i++) {

            // Logika pro styl čáry (tečkovaná / čárkovaná / plná)
            boolean shouldDraw = true;

            if (style == LineStyle.DOTTED) {
                // Tečka bude velká přesně jako tloušťka, mezera bude 2x větší
                int period = 3 * thickness;
                int dashLength = 1 * thickness; // Tohle zaručí, že to bude tvar 10x10 (čtverec)

                shouldDraw = (i % period) < dashLength;
            }
             else if (style == LineStyle.DASHED) {
                // Základ: 20 px celkem (10 px čára, 10 px mezera)
                int period = 20 * thickness;
                int dashLength = 10 * thickness;

                shouldDraw = (i % period) < dashLength;
            }

            if (shouldDraw) {
                drawThickPixel(Math.round(x), Math.round(y), thickness, color);
            }

            // Posuneme se dál po pomyslné přímce (i když jsme pixel nevykreslili)
            x += xIncrement;
            y += yIncrement;
        }

//        int plus = 1;
//        if (style == LineStyle.DOTTED)
//            plus = 5;
//
//        if (dx > dy){
//            float k = (float) (y2 - y1) / (float) (x2 - x1); //k - jak moc to klesá/stoupá
//            float q = y1 - k * x1; //posun na ose y
//
//            if (x1 > x2){
//                int tempX = x1;
//                x1 = x2;
//                x2 = tempX;
//
//                int tempY = y1;
//                y1 = y2;
//                y2 = tempY;
//            }
//
//            for (int x = x1; x <= x2; x+=plus) {
//                float y = k * x + q;
//
//                int roundedY = Math.round(y);
//
//                raster.setPixel(x, roundedY, 0xffffff); // 0xffffff je bílá lol
//            }
//        }
//        else{
//            if (y1 > y2) {
//                int temp = x1;
//                x1 = x2;
//                x2 = temp;
//
//                temp = y1;
//                y1 = y2;
//                y2 = temp;
//            }
//
//            float k = 0;
//            // Ošetření dělení nulou pro čistě svislou čáru
//            if (dx != 0) {
//                k = (float) (y2 - y1) / (float) (x2 - x1);
//            }
//
//            float q = y1 - k * x1;
//
//            for (int y = y1; y <= y2; y+=plus) {
//                float x;
//                if (dx == 0) {
//                    x = x1;
//                } else {
//                    x = (y - q) / k;
//                }
//
//                raster.setPixel(Math.round(x), y, 0xffffff);
//            }
//        }
    }
    private void drawThickPixel(int cx, int cy, int thickness, Color color) {
        if (thickness <= 1) {
            raster.setPixel(cx, cy, color.getRGB());
            return;
        }

        double radius = thickness / 2.0;
        double radiusSq = radius * radius; // Umocněný poloměr (pro porovnání)
        int half = (int) Math.ceil(radius);

        for (int dx = -half; dx <= half; dx++) {
            for (int dy = -half; dy <= half; dy++) {
                // Pythagorova věta: vzdálenost od středu umocněná na druhou
                double distSq = dx * dx + dy * dy;

                // Pokud je vzdálenost menší nebo rovna poloměru, pixel obarvíme
                if (distSq <= radiusSq) {
                    int x = cx + dx;
                    int y = cy + dy;

                    if (x >= 0 && x < raster.getWidth() && y >= 0 && y < raster.getHeight()) {
                        raster.setPixel(x, y, color.getRGB());
                    }
                }
            }
        }
    }
}
