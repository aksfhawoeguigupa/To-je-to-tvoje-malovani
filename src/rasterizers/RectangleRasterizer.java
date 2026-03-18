package rasterizers;

import models.enums.LineStyle;
import models.shapes.Line;
import models.shapes.Rectangle;
import rasters.Raster;
import rasterizers.LineRasterizer;

import java.awt.*;

public class RectangleRasterizer implements Rasterizer<Rectangle> {
    private final LineRasterizer lineRasterizer;

    public RectangleRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    @Override
    public void rasterize(Rectangle rectangle, LineStyle style, Color color, int thickness) {
        int x1 = rectangle.getX1();
        int y1 = rectangle.getY1();
        int x2 = rectangle.getX2();
        int y2 = rectangle.getY2();

        // 1. Horní hrana (zleva doprava)
        lineRasterizer.rasterize(new Line(x1, y1, x2, y1), style, color, thickness);

        // 2. Pravá hrana (shora dolů)
        lineRasterizer.rasterize(new Line(x2, y1, x2, y2), style, color, thickness);

        // 3. Spodní hrana (zprava doleva)
        lineRasterizer.rasterize(new Line(x2, y2, x1, y2), style, color, thickness);

        // 4. Levá hrana (zdola nahoru)
        lineRasterizer.rasterize(new Line(x1, y2, x1, y1), style, color, thickness);
    }
}
