package rasterizers;

import models.shapes.Line;
import models.enums.LineStyle;

import java.awt.*;

public interface Rasterizer<T> {
    void rasterize(T shape, LineStyle style, Color color, int thickness);
}
