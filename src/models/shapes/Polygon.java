package models.shapes;


import java.util.ArrayList;
import java.util.List;

public class Polygon {
    private final List<Point> points = new ArrayList<>();

    // Přidání nového bodu do seznamu
    public void addPoint(Point point) {
        points.add(point);
    }

    // Vrátí všechny body
    public List<Point> getPoints() {
        return points;
    }

    // Zjistí, kolik má polygon momentálně bodů
    public int getSize() {
        return points.size();
    }
}
