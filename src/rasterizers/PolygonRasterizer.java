package rasterizers;

import models.enums.LineStyle;
import models.shapes.Polygon;
import models.shapes.Line;
import java.awt.Color;
import models.shapes.Point;

public class PolygonRasterizer implements Rasterizer<Polygon> {

    private final LineRasterizer lineRasterizer;

    public PolygonRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    @Override
    public void rasterize(Polygon polygon, LineStyle style, Color color, int thickness) {
        // Polygon ze 1 nebo 0 bodů nejde nakreslit
        if (polygon.getSize() < 2) {
            return;
        }

        // Nakreslíme čáry mezi všemi body
        for (int i = 0; i < polygon.getSize() - 1; i++) {
            Point p1 = polygon.getPoints().get(i);
            Point p2 = polygon.getPoints().get(i + 1);
            lineRasterizer.rasterize(new Line(p1.x, p1.y, p2.x, p2.y), style, color, thickness);
        }

        // UZAVŘENÍ POLYGONU: Spojíme poslední nakliknutý bod s tím úplně prvním
        Point first = polygon.getPoints().get(0);
        Point last = polygon.getPoints().get(polygon.getSize() - 1);
        lineRasterizer.rasterize(new Line(last.x, last.y, first.x, first.y), style, color, thickness);
    }
}