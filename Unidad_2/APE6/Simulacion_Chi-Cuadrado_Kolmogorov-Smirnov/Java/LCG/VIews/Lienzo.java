package LCG.VIews;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Plano cartesiano sencillo sobre Java2D: convierte coordenadas de datos a píxeles,
 * dibuja ejes, marcas, título y leyenda, y guarda la imagen como PNG.
 * Es un ayudante interno de {@link VistaGraficosJava2D}.
 */
final class Lienzo {

    private static final int ANCHO = 960, ALTO = 540;
    private static final int IZQ = 80, DER = 30, ARRIBA = 75, ABAJO = 60;

    private final BufferedImage imagen = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
    private final Graphics2D g = imagen.createGraphics();
    private final double xMin, xMax, yMin, yMax;
    private final boolean xLogaritmica;
    private final List<Object[]> leyenda = new ArrayList<>();

    Lienzo(double xMin, double xMax, double yMin, double yMax, boolean xLogaritmica) {
        this.xMin = xLogaritmica ? Math.log10(xMin) : xMin;
        this.xMax = xLogaritmica ? Math.log10(xMax) : xMax;
        this.yMin = yMin;
        this.yMax = yMax;
        this.xLogaritmica = xLogaritmica;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, ANCHO, ALTO);
    }

    int px(double x) {
        double v = xLogaritmica ? Math.log10(x) : x;
        return (int) Math.round(IZQ + (v - xMin) / (xMax - xMin) * (ANCHO - IZQ - DER));
    }

    int py(double y) {
        return (int) Math.round(ALTO - ABAJO - (y - yMin) / (yMax - yMin) * (ALTO - ARRIBA - ABAJO));
    }

    Graphics2D graficos() {
        return g;
    }

    /** Paso "redondo" (1, 2 o 5 por potencia de 10) para obtener unas 5 marcas en el eje Y. */
    static double pasoRedondo(double rango) {
        double bruto = rango / 5;
        double potencia = Math.pow(10, Math.floor(Math.log10(bruto)));
        double fraccion = bruto / potencia;
        return (fraccion <= 1.2 ? 1 : fraccion <= 2.5 ? 2 : fraccion <= 6 ? 5 : 10) * potencia;
    }

    void ejes(String etiquetaX, String etiquetaY, double[] marcasX, String formatoX, String formatoY) {
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        double paso = pasoRedondo(yMax - yMin);
        for (int i = 0; yMin + i * paso <= yMax + 1e-9; i++) {
            double y = yMin + i * paso;
            g.setColor(new Color(230, 230, 230));
            g.drawLine(IZQ, py(y), ANCHO - DER, py(y));
            g.setColor(Color.DARK_GRAY);
            String texto = String.format(Locale.ROOT, formatoY, y);
            g.drawString(texto, IZQ - 8 - g.getFontMetrics().stringWidth(texto), py(y) + 4);
        }
        for (double x : marcasX) {
            g.setColor(Color.DARK_GRAY);
            g.drawLine(px(x), ALTO - ABAJO, px(x), ALTO - ABAJO + 5);
            String texto = String.format(Locale.ROOT, formatoX, x);
            g.drawString(texto, px(x) - g.getFontMetrics().stringWidth(texto) / 2, ALTO - ABAJO + 20);
        }
        g.setColor(Color.BLACK);
        g.drawRect(IZQ, ARRIBA, ANCHO - IZQ - DER, ALTO - ARRIBA - ABAJO);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        g.drawString(etiquetaX, (ANCHO + IZQ - DER - g.getFontMetrics().stringWidth(etiquetaX)) / 2, ALTO - 18);
        Graphics2D rotado = (Graphics2D) g.create();
        rotado.rotate(-Math.PI / 2);
        rotado.drawString(etiquetaY, -(ALTO + ARRIBA - ABAJO + g.getFontMetrics().stringWidth(etiquetaY)) / 2, 22);
        rotado.dispose();
    }

    void titulo(String linea1, String linea2) {
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString(linea1, (ANCHO - g.getFontMetrics().stringWidth(linea1)) / 2, 28);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        g.drawString(linea2, (ANCHO - g.getFontMetrics().stringWidth(linea2)) / 2, 52);
    }

    void linea(double x1, double y1, double x2, double y2, Color color, float grosor, boolean discontinua) {
        Stroke anterior = g.getStroke();
        g.setColor(color);
        g.setStroke(discontinua
                ? new BasicStroke(grosor, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{8f, 6f}, 0f)
                : new BasicStroke(grosor));
        g.drawLine(px(x1), py(y1), px(x2), py(y2));
        g.setStroke(anterior);
    }

    void agregarLeyenda(String texto, Color color) {
        leyenda.add(new Object[]{texto, color});
    }

    /** Dibuja la leyenda en la esquina indicada: true = arriba a la izquierda, false = abajo a la derecha. */
    void dibujarLeyenda(boolean arribaIzquierda) {
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        int ancho = 0;
        for (Object[] e : leyenda) ancho = Math.max(ancho, g.getFontMetrics().stringWidth((String) e[0]));
        int alto = leyenda.size() * 18 + 8;
        int x = arribaIzquierda ? IZQ + 10 : ANCHO - DER - ancho - 45;
        int y = arribaIzquierda ? ARRIBA + 10 : ALTO - ABAJO - alto - 10;
        g.setColor(new Color(255, 255, 255, 230));
        g.fillRect(x, y, ancho + 35, alto);
        g.setColor(Color.GRAY);
        g.drawRect(x, y, ancho + 35, alto);
        for (int i = 0; i < leyenda.size(); i++) {
            g.setColor((Color) leyenda.get(i)[1]);
            g.fillRect(x + 8, y + 10 + i * 18, 16, 8);
            g.setColor(Color.BLACK);
            g.drawString((String) leyenda.get(i)[0], x + 30, y + 18 + i * 18);
        }
    }

    Path guardar(Path ruta) throws IOException {
        g.dispose();
        ImageIO.write(imagen, "png", ruta.toFile());
        return ruta;
    }
}
