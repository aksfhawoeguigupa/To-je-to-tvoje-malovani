package views;

import controllers.CanvasController;
import rasters.Raster;
import rasters.RasterBufferedImage;
import models.enums.ShapeMode;
import models.enums.LineStyle;

import javax.swing.*;
import java.awt.*;
import java.io.Serial;

public class MainFrame extends JFrame{
    private final Raster raster;
    private final JPanel canvasPanel;
    private final CanvasController controller;

    public MainFrame(int width, int height) {
        // 1. NASTAVENÍ OKNA
        setTitle("Kreslící aplikace");
        setLayout(new BorderLayout());
        setResizable(true);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // 2. VYTVOŘENÍ PLÁTNA A RASTRU
        raster = new RasterBufferedImage(width, height);
        canvasPanel = new JPanel() {
            @Serial
            private static final long serialVersionUID = 1L;

            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                raster.repaint(g);
            }
        };
        canvasPanel.setPreferredSize(new Dimension(width, height));

        // 3. VYTVOŘENÍ A PROPOJENÍ CONTROLLERU
        // Okno vytvoří ovladač a dá mu k dispozici rastr a plátno
        controller = new CanvasController(raster, canvasPanel);

        // Myš už neposlouchá okno, ale náš nový Controller
        canvasPanel.addMouseListener(controller);
        canvasPanel.addMouseMotionListener(controller);

        // 4. VYTVOŘENÍ MENU (TOOLBARU)
        createToolbar();

        // 5. FINÁLNÍ SESTAVENÍ OKNA
        add(canvasPanel, BorderLayout.CENTER);
        pack();

        canvasPanel.requestFocus();
        canvasPanel.requestFocusInWindow();
    }

    // Pro lepší čitelnost je dobré dát tvorbu menu do samostatné metody
    private void createToolbar() {
        JPanel toolbar = new JPanel();

        // Tlačítka tvarů
        JRadioButton rbShapeLine = new JRadioButton("Čára", true);
        JRadioButton rbShapeCircle = new JRadioButton("Kružnice");
        JRadioButton rbShapeRect = new JRadioButton("Obdélník");
        JRadioButton rbShapePolygon = new JRadioButton("Polygon");
        JRadioButton btnEraser = new JRadioButton("Guma");
        JRadioButton btnFill = new JRadioButton("Výplň");
        JRadioButton btnDrag = new JRadioButton("Přesunout");


        ButtonGroup shapeGroup = new ButtonGroup();
        shapeGroup.add(rbShapeLine);
        shapeGroup.add(rbShapeCircle);
        shapeGroup.add(rbShapeRect);
        shapeGroup.add(rbShapePolygon);
        shapeGroup.add(btnEraser);
        shapeGroup.add(btnFill);
        shapeGroup.add(btnDrag);

        // Tlačítka stylů
        JRadioButton rbSolid = new JRadioButton("Plná", true);
        JRadioButton rbDashed = new JRadioButton("Přerušovaná");
        JRadioButton rbDotted = new JRadioButton("Tečkovaná");

        ButtonGroup group = new ButtonGroup();
        group.add(rbSolid);
        group.add(rbDashed);
        group.add(rbDotted);

        // --- ZMĚNA: TLAČÍTKA HLÁSÍ KLIKNUTÍ CONTROLLERU ---
        rbSolid.addActionListener(e -> controller.setLineStyle(LineStyle.SOLID));
        rbDashed.addActionListener(e -> controller.setLineStyle(LineStyle.DASHED));
        rbDotted.addActionListener(e -> controller.setLineStyle(LineStyle.DOTTED));

        rbShapeLine.addActionListener(e -> controller.setShapeMode(ShapeMode.LINE));
        rbShapeCircle.addActionListener(e -> controller.setShapeMode(ShapeMode.CIRCLE));
        rbShapeRect.addActionListener(e -> controller.setShapeMode(ShapeMode.RECTANGLE));
        rbShapePolygon.addActionListener((e -> controller.setShapeMode(ShapeMode.POLYGON)));
        btnEraser.addActionListener(e -> controller.setShapeMode(ShapeMode.ERASER));
        btnFill.addActionListener(e -> controller.setShapeMode(ShapeMode.FILL));
        btnDrag.addActionListener(e -> controller.setShapeMode(ShapeMode.DRAG));




        // Skládání do lišty
        toolbar.add(rbSolid);
        toolbar.add(rbDashed);
        toolbar.add(rbDotted);
        toolbar.add(new JLabel(" | Tvar: "));
        toolbar.add(rbShapeLine);
        toolbar.add(rbShapeCircle);
        toolbar.add(rbShapeRect);
        toolbar.add(rbShapePolygon);
        toolbar.add(btnEraser);
        toolbar.add(btnFill);
        toolbar.add(btnDrag);


        add(toolbar, BorderLayout.NORTH);

        // --------------
        // ---- GUMA ----
        // --------------
        // TLAČÍTKO SMAZAT VŠE
        JButton btnClear = new JButton("Smazat vše");
        btnClear.addActionListener(e -> controller.clearCanvas());
        toolbar.add(btnClear);

        //---------------
        // --- BARVY ----
        //---------------
        // Vytvoříme tlačítko a nastavíme černou barvu (výchozí)
        JButton btnColor = new JButton("Barva");
        btnColor.setBackground(Color.BLACK);
        btnColor.setForeground(Color.WHITE); // Bílý text, aby byl na černém pozadí vidět

        // Co se stane po kliknutí?
        btnColor.addActionListener(e -> {
            // Otevře se systémová paleta. První parametr je rodič (okno), druhý je titulek, třetí je aktuální barva
            Color newColor = JColorChooser.showDialog(this, "Vyberte barvu kreslení", btnColor.getBackground());

            // Pokud uživatel paletu nezavřel křížkem, ale opravdu něco vybral:
            if (newColor != null) {
                // A) Řekneme Controlleru, ať s ní odteď kreslí
                controller.setCurrentColor(newColor);

                // B) Obarvíme samotné tlačítko, aby uživatel viděl, co má vybráno
                btnColor.setBackground(newColor);

                // C) (Volitelné) Pokud je vybraná barva hodně světlá, změníme text tlačítka na černý, aby byl čitelný
                if (newColor.getRed() + newColor.getGreen() + newColor.getBlue() > 400) {
                    btnColor.setForeground(Color.BLACK);
                } else {
                    btnColor.setForeground(Color.WHITE);
                }
            }
        });

        // Nakonec tlačítko přidáme do lišty (toolbar)
        toolbar.add(new JLabel(" | "));
        toolbar.add(btnColor);


        // ------------------
        // ---- TLOUŠŤKA ----
        // ------------------
        toolbar.add(new JLabel(" Tloušťka: "));

        JSlider sliderThickness = new JSlider(2, 101, 2);
        sliderThickness.setPreferredSize(new Dimension(150, 40)); // Aby nebyl moc dlouhý

        sliderThickness.setMajorTickSpacing(10);
        sliderThickness.setMinorTickSpacing(1);
        sliderThickness.setPaintTicks(true);
        sliderThickness.setPaintLabels(true);

        sliderThickness.addChangeListener(e -> {
            int value = sliderThickness.getValue();
            controller.setThickness(value);
        });

        toolbar.add(sliderThickness);
    }
}
