package models.shapes;

public class Circle {
    // Souřadnice středu kružnice
    private final int x;
    private final int y;

    // Poloměr kružnice
    private final int radius;

    // Konstruktor
    public Circle(int x, int y, int radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    // Gettry, aby si Rasterizer mohl tyto hodnoty přečíst
    public int getX() { return x; }
    public int getY() { return y; }
    public int getRadius() { return radius; }
}
