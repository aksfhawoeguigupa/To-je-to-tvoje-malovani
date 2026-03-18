package controllers;

import models.enums.LineStyle;
import models.enums.ShapeMode;
import models.shapes.Circle;
import models.shapes.Line;
import models.shapes.Rectangle;
import models.shapes.Polygon;
import models.shapes.Point;
import rasterizers.CircleRasterizer;
import rasterizers.LineRasterizer;
import rasterizers.PolygonRasterizer;
import rasterizers.RectangleRasterizer;
import rasters.Raster;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public class CanvasController extends MouseAdapter{
    // Odkazy na věci z okna
    private final Raster raster;
    private final JPanel panel;

    // Naši malováči
    private final LineRasterizer lineRasterizer;
    private final CircleRasterizer circleRasterizer;
    private final RectangleRasterizer rectangleRasterizer;
    private final PolygonRasterizer polygonRasterizer;

    // Paměť - stavy aplikace
    private Point startPoint;
    private Polygon currentPolygon = new Polygon();
    private BufferedImage imgBackup;

    private LineStyle currentLineStyle = LineStyle.SOLID;
    private ShapeMode currentShapeMode = ShapeMode.LINE; // Výchozí tvar
    private Color currentColor = Color.WHITE;
    private Color backgroundColor = Color.BLACK;
    private int currentThickness = 2;

    // DRAG
    private java.util.List<Point> draggedPixels = new java.util.ArrayList<>();
    private Color draggedColor;
    private Point dragOrigin;

    // Konstruktor - sem nám okno (View) pošle paměť a plátno
    public CanvasController(Raster raster, JPanel panel) {
        this.raster = raster;
        this.panel = panel;
        this.lineRasterizer = new LineRasterizer(raster);
        this.circleRasterizer = new CircleRasterizer(raster);
        this.rectangleRasterizer = new RectangleRasterizer(this.lineRasterizer);
        this.polygonRasterizer = new PolygonRasterizer(this.lineRasterizer);
    }

    // Těmito metodami nám okno (View) říká, na co uživatel zrovna klikl v menu
    public void setShapeMode(ShapeMode mode) {
        this.currentShapeMode = mode;

        this.startPoint = null;
        this.imgBackup = null;
        if (mode != ShapeMode.POLYGON) {
            this.currentPolygon = new Polygon(); // Zrušíme rozpracovaný polygon
        }
        panel.repaint();
    }
    public void setLineStyle(LineStyle style) {
        this.currentLineStyle = style;
    }
    public void setCurrentColor(Color color) { this.currentColor = color; }
    public void setBackgroundColor(Color color) { this.backgroundColor = color; }
    public void setThickness(int thickness) { this.currentThickness = thickness; }
    // =========================================================
    // LOGIKA PRO MYŠ
    // =========================================================

    @Override
    public void mouseReleased(MouseEvent e) {
        // REŽIM PŘESUNU (Upuštění a trvalé zapsání)
        if (currentShapeMode == ShapeMode.DRAG) {
            if (!draggedPixels.isEmpty()) {
                drawBackup();
                int dx = e.getX() - dragOrigin.x;
                int dy = e.getY() - dragOrigin.y;

                // Tady pixely skutečně propálíme do rastru na jejich nové pozici
                for (Point p : draggedPixels) {
                    int newX = p.x + dx;
                    int newY = p.y + dy;
                    // Kontrola, abychom nekreslili mimo monitor
                    if (newX >= 0 && newX < raster.getImg().getWidth() && newY >= 0 && newY < raster.getImg().getHeight()) {
                        raster.setPixel(newX, newY, draggedColor.getRGB());
                    }
                }

                // Uklidíme po sobě
                draggedPixels.clear();
                imgBackup = null;
                panel.repaint();
            }
            return;
        }


        // 1. VÝJIMKA PRO POLYGON (má jiný životní cyklus, N-kliků)
        if (currentShapeMode == ShapeMode.POLYGON) {
            if (e.getButton() == MouseEvent.BUTTON3) {
                drawBackup();
                polygonRasterizer.rasterize(currentPolygon, currentLineStyle, currentColor, currentThickness);
                // Pravé tlačítko: zahodíme rozpracovaný polygon a uklidíme
                currentPolygon = new Polygon();
                imgBackup = null;
                panel.repaint();
                return;
            }

            // Levé tlačítko: Přidáme bod (pokud je to první bod, uděláme zálohu)
            if (currentPolygon.getSize() == 0) {
                BufferedImage currentImg = raster.getImg();
                imgBackup = new BufferedImage(currentImg.getWidth(), currentImg.getHeight(), currentImg.getType());
                imgBackup.getGraphics().drawImage(currentImg, 0, 0, null);
            }

            // Zjistíme, od kterého bodu počítat Shift (poslední přidaný bod)
            Point origin = currentPolygon.getSize() > 0 ? currentPolygon.getPoints().get(currentPolygon.getSize() - 1) : new Point(e.getX(), e.getY());
            currentPolygon.addPoint(getEndPoint(e, origin));

            // Překreslíme čisté pozadí a na něj hodíme aktuální stav polygonu
            raster.getGraphics().drawImage(imgBackup, 0, 0, null);
            polygonRasterizer.rasterize(currentPolygon, currentLineStyle, currentColor, currentThickness);
            panel.repaint();
            return; // Zde pro Polygon končíme, nepokračujeme dál!
        }

        // Guma a Plechovka pracují přímo s plátnem, takže nesmí dělat ani obnovovat zálohy!
        if (currentShapeMode == ShapeMode.ERASER || currentShapeMode == ShapeMode.FILL) {
            startPoint = null; // Jen zahodíme bod, aby guma příště nezačala od starého
            return; // A rovnou končíme metodu!
        }

        // =========================================================
        // 2. KLASICKÉ 2-KLIKOVÉ TVARY (Čára, Kruh, Obdélník)
        // =========================================================
        if (startPoint == null) {
            // PRVNÍ KLIKNUTÍ: Uložíme startovní bod a vyfotíme plátno
            startPoint = new Point(e.getX(), e.getY());

            BufferedImage currentImg = raster.getImg();
            imgBackup = new BufferedImage(currentImg.getWidth(), currentImg.getHeight(), currentImg.getType());
            imgBackup.getGraphics().drawImage(currentImg, 0, 0, null);
        } else {
            // DRUHÉ KLIKNUTÍ: Získáme konečný bod a trvale nakreslíme finální tvar
            drawBackup();

            Point endPoint = getEndPoint(e, startPoint);

            switch (currentShapeMode) {
                case LINE:
                    lineRasterizer.rasterize(new Line(startPoint.x, startPoint.y, endPoint.x, endPoint.y), currentLineStyle, currentColor, currentThickness);
                    break;
                case CIRCLE:
                    int dx = endPoint.x - startPoint.x;
                    int dy = endPoint.y - startPoint.y;
                    int radius = (int) Math.round(Math.sqrt(dx * dx + dy * dy));
                    circleRasterizer.rasterize(new Circle(startPoint.x, startPoint.y, radius), currentLineStyle, currentColor, currentThickness);
                    break;
                case RECTANGLE:
                    rectangleRasterizer.rasterize(new Rectangle(startPoint.x, startPoint.y, endPoint.x, endPoint.y), currentLineStyle, currentColor, currentThickness);
                    break;
            }

            // Překreslíme monitor a uklidíme paměť pro další kreslení
            panel.repaint();
            startPoint = null;
            imgBackup = null;
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        // Kreslíme náhled jen tehdy, když už máme něco rozpracovaného (máme zálohu)
        if (imgBackup == null) {
            return;
        }

        // Obnova čistého plátna ze zálohy
        Graphics2D g2d = (Graphics2D) raster.getGraphics();
        g2d.drawImage(imgBackup, 0, 0, null);

        // PRO NÁHLED (PREVIEW)
        switch (currentShapeMode) {
            case POLYGON:
                if (currentPolygon.getSize() > 0) {
                    // Vykreslíme to, co už máme v polygonu pevně dané
                    polygonRasterizer.rasterize(currentPolygon, currentLineStyle, currentColor, currentThickness);

                    // Přidáme náhledovou čáru od posledního bodu k myši
                    Point lastPoint = currentPolygon.getPoints().get(currentPolygon.getSize() - 1);
                    Point endPoint = getEndPoint(e, lastPoint);
                    lineRasterizer.rasterize(new Line(lastPoint.x, lastPoint.y, endPoint.x, endPoint.y), currentLineStyle, currentColor, currentThickness);
                }
                break;

            case LINE:
                Point endPointLine = getEndPoint(e, startPoint);
                lineRasterizer.rasterize(new Line(startPoint.x, startPoint.y, endPointLine.x, endPointLine.y), currentLineStyle, currentColor, currentThickness);
                break;

            case CIRCLE:
                Point endPointCircle = getEndPoint(e, startPoint);
                int dx = endPointCircle.x - startPoint.x;
                int dy = endPointCircle.y - startPoint.y;
                int radius = (int) Math.round(Math.sqrt(dx * dx + dy * dy));
                circleRasterizer.rasterize(new Circle(startPoint.x, startPoint.y, radius), currentLineStyle, currentColor, currentThickness);
                break;

            case RECTANGLE:
                Point endPointRect = getEndPoint(e, startPoint);
                rectangleRasterizer.rasterize(new Rectangle(startPoint.x, startPoint.y, endPointRect.x, endPointRect.y), currentLineStyle, currentColor, currentThickness);
                break;
        }

        panel.repaint();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        // Když uživatel zmáčkne myš v režimu GUMA, uložíme si počáteční bod pro tažení
        if (currentShapeMode == ShapeMode.ERASER) {
            startPoint = new Point(e.getX(), e.getY());

            lineRasterizer.rasterize(new Line(startPoint.x, startPoint.y, startPoint.x, startPoint.y), LineStyle.SOLID, backgroundColor, currentThickness);

            panel.repaint();
        }

        if (currentShapeMode == ShapeMode.FILL) {
            floodFill(e.getX(), e.getY(), currentColor);
            panel.repaint();
        }

        // REŽIM PŘESUNU (Zachycení objektu)
        if (currentShapeMode == ShapeMode.DRAG) {
            collectAndErasePixels(e.getX(), e.getY());
            if (!draggedPixels.isEmpty()) {
                dragOrigin = new Point(e.getX(), e.getY()); // Zapamatujeme si, kde jsme myš stiskli
                createBackup(); // Vyfotíme si plátno s čerstvě vyříznutou DÍROU
            }
            panel.repaint();
            return;
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        // Pokud uživatel táhne myší a má zapnutou gumu
        if (currentShapeMode == ShapeMode.ERASER && startPoint != null) {
            Point currentPoint = new Point(e.getX(), e.getY());

            // Nakreslíme čáru BARVOU POZADÍ z minulého bodu do aktuálního
            lineRasterizer.rasterize(new Line(startPoint.x, startPoint.y, currentPoint.x, currentPoint.y), LineStyle.SOLID, backgroundColor, currentThickness);

            // Posuneme bod, aby další čára plynule navazovala!
            startPoint = currentPoint;
            panel.repaint();
        }

        // REŽIM PŘESUNU (Kreslení létajícího ducha)
        if (currentShapeMode == ShapeMode.DRAG && !draggedPixels.isEmpty()) {
            drawBackup(); // Na plátno hodíme čistou zálohu (s vyříznutou dírou)

            int dx = e.getX() - dragOrigin.x; // O kolik se pohla myš do strany
            int dy = e.getY() - dragOrigin.y; // O kolik se pohla myš nahoru/dolů

            // Na monitor bleskově nakreslíme ducha posunutých pixelů
            Graphics g = raster.getGraphics();
            g.setColor(draggedColor);
            for (Point p : draggedPixels) {
                g.fillRect(p.x + dx, p.y + dy, 1, 1);
            }
            panel.repaint();
            return;
        }
    }

    // Metoda pro Shift a 45 stupňů
    private Point getEndPoint(MouseEvent e, Point origin) {
        int newX = e.getX();
        int newY = e.getY();

        if (e.isShiftDown() && origin != null) {
            int dx = newX - origin.x;
            int dy = newY - origin.y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            double angle = Math.atan2(dy, dx);
            double snappedAngle = Math.round(angle / (Math.PI / 4)) * (Math.PI / 4);
            newX = origin.x + (int) (distance * Math.cos(snappedAngle));
            newY = origin.y + (int) (distance * Math.sin(snappedAngle));
        }

        return new Point(newX, newY);
    }

    // =========================================================
    // POMOCNÉ METODY PRO PRÁCI S PLÁTNEM
    // =========================================================

    // Vytvoří čistou zálohu plátna
    private void createBackup() {
        BufferedImage currentImg = raster.getImg();
        imgBackup = new BufferedImage(currentImg.getWidth(), currentImg.getHeight(), currentImg.getType());
        imgBackup.getGraphics().drawImage(currentImg, 0, 0, null);
    }

    // Obnoví plátno ze zálohy (smaže "duchy" z náhledu)
    private void drawBackup() {
        if (imgBackup != null) {
            raster.getGraphics().drawImage(imgBackup, 0, 0, null);
        }
    }

    public void clearCanvas() {
        Graphics g = raster.getImg().getGraphics();
        g.setColor(backgroundColor);
        g.fillRect(0, 0, raster.getImg().getWidth(), raster.getImg().getHeight());

        // Zrušíme i jakékoliv rozpracované tvary
        startPoint = null;
        imgBackup = null;
        currentPolygon = new Polygon();

        panel.repaint();
    }

    // Vybarvení
    private void floodFill(int x, int y, Color fillColor) {
        BufferedImage img = raster.getImg();
        int targetColor = img.getRGB(x, y); // Barva, na kterou jsme klikli
        int replacementColor = fillColor.getRGB();

        // Pokud je barva, na kterou jsme klikli, stejná jako ta, co chceme barvit, nic neděláme
        if (targetColor == replacementColor) return;

        // Použijeme frontu bodů, které musíme ještě "navštívit"
        java.util.Queue<Point> queue = new java.util.LinkedList<>();
        queue.add(new Point(x, y));

        while (!queue.isEmpty()) {
            Point p = queue.poll();

            // Pokud je bod mimo plátno, přeskočíme ho
            if (p.x < 0 || p.x >= img.getWidth() || p.y < 0 || p.y >= img.getHeight()) continue;

            // Pokud má bod barvu, kterou chceme přebarvit
            if (img.getRGB(p.x, p.y) == targetColor) {
                // Přebarvíme pixel
                raster.setPixel(p.x, p.y, replacementColor);

                // Přidáme sousední pixely do fronty
                queue.add(new Point(p.x + 1, p.y));
                queue.add(new Point(p.x - 1, p.y));
                queue.add(new Point(p.x, p.y + 1));
                queue.add(new Point(p.x, p.y - 1));
            }
        }
    }

    private void collectAndErasePixels(int x, int y) {
        draggedPixels.clear();
        BufferedImage img = raster.getImg();
        int targetColor = img.getRGB(x, y);

        // Zabráníme tomu, aby uživatel omylem "chytil a přesunul" celé pozadí
        if (targetColor == backgroundColor.getRGB()) return;

        draggedColor = new Color(targetColor);
        int replacementColor = backgroundColor.getRGB();

        java.util.Queue<Point> queue = new java.util.LinkedList<>();
        queue.add(new Point(x, y));

        // Tabulka pro zapamatování, kde už jsme byli
        boolean[][] visited = new boolean[img.getWidth()][img.getHeight()];
        visited[x][y] = true;

        while (!queue.isEmpty()) {
            Point p = queue.poll();

            if (img.getRGB(p.x, p.y) == targetColor) {
                draggedPixels.add(new Point(p.x, p.y)); // Uložíme pixel do paměti
                raster.setPixel(p.x, p.y, replacementColor); // "Vyřízneme" ho z plátna

                // Prohledáváme sousedy
                if (p.x + 1 < img.getWidth() && !visited[p.x + 1][p.y]) { queue.add(new Point(p.x + 1, p.y)); visited[p.x + 1][p.y] = true; }
                if (p.x - 1 >= 0 && !visited[p.x - 1][p.y]) { queue.add(new Point(p.x - 1, p.y)); visited[p.x - 1][p.y] = true; }
                if (p.y + 1 < img.getHeight() && !visited[p.x][p.y + 1]) { queue.add(new Point(p.x, p.y + 1)); visited[p.x][p.y + 1] = true; }
                if (p.y - 1 >= 0 && !visited[p.x][p.y - 1]) { queue.add(new Point(p.x, p.y - 1)); visited[p.x][p.y - 1] = true; }
            }
        }
    }
}
