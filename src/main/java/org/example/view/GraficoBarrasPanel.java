package org.example.view;

import org.example.model.ItemReporte;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// Gráfico de barras simple dibujado con Graphics2D (sin librerías externas)
public class GraficoBarrasPanel extends JPanel {

    private static final Color[] COLORES = {
            new Color(46, 125, 110), new Color(230, 126, 34),
            new Color(52, 152, 219), new Color(155, 89, 182),
            new Color(231, 76, 60), new Color(241, 196, 15)
    };

    private List<ItemReporte> datos = new ArrayList<>();
    private final String titulo;

    public GraficoBarrasPanel(String titulo) {
        this.titulo = titulo;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(400, 300));
    }

    public void setDatos(List<ItemReporte> datos) {
        this.datos = datos;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();
        int margenIzq = 40;
        int margenDer = 20;
        int margenSup = 40;
        int margenInf = 40;

        g2.setColor(Color.DARK_GRAY);
        g2.setFont(EstiloUI.FUENTE_SUBTITULO);
        g2.drawString(titulo, margenIzq, 25);

        if (datos == null || datos.isEmpty()) {
            g2.setFont(EstiloUI.FUENTE_NORMAL);
            g2.drawString("No hay datos para mostrar.", margenIzq, alto / 2);
            return;
        }

        int maximo = 0;
        for (ItemReporte item : datos) {
            maximo = Math.max(maximo, item.getCantidad());
        }

        int altoGrafico = alto - margenSup - margenInf;
        int anchoGrafico = ancho - margenIzq - margenDer;
        int anchoBarra = anchoGrafico / datos.size();

        // Ejes
        g2.setColor(Color.GRAY);
        g2.drawLine(margenIzq, margenSup, margenIzq, alto - margenInf);
        g2.drawLine(margenIzq, alto - margenInf, ancho - margenDer, alto - margenInf);

        g2.setFont(EstiloUI.FUENTE_NORMAL);
        FontMetrics fm = g2.getFontMetrics();

        for (int i = 0; i < datos.size(); i++) {
            ItemReporte item = datos.get(i);
            int altoBarra = maximo == 0 ? 0 : (int) ((double) item.getCantidad() / maximo * (altoGrafico - 20));
            int x = margenIzq + i * anchoBarra + anchoBarra / 6;
            int y = alto - margenInf - altoBarra;
            int w = anchoBarra * 2 / 3;

            g2.setColor(COLORES[i % COLORES.length]);
            g2.fillRect(x, y, w, altoBarra);

            g2.setColor(Color.DARK_GRAY);
            String cantidad = String.valueOf(item.getCantidad());
            g2.drawString(cantidad, x + (w - fm.stringWidth(cantidad)) / 2, y - 5);

            String etiqueta = item.getDescripcion();
            g2.drawString(etiqueta, x + (w - fm.stringWidth(etiqueta)) / 2, alto - margenInf + 18);
        }
    }
}
