package clubDeportivoSeneca.gui.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Map;

import javax.swing.JPanel;

// grafica de lineas
public class GraficaLineas extends JPanel {

    private static final long serialVersionUID = 1L;
	private String titulo = "";
    private String ejeY = "";
    private Map<String, Double> datos = null;

    public GraficaLineas() {
        setBackground(Color.WHITE);
    }

    // vuelve a dibujar cuando cambian los datos
    public void setDatos(String titulo, String ejeY, Map<String, Double> datos) {
        this.titulo = titulo;
        this.ejeY = ejeY;
        this.datos = datos;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString(titulo, 20, 28);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));

        if (datos == null || datos.isEmpty()) {
            g2.drawString("Sin datos para mostrar", getWidth() / 2 - 70, getHeight() / 2);
            return;
        }

        int izquierda = 70;
        int derecha = getWidth() - 30;
        int arriba = 60;
        int abajo = getHeight() - 50;
        int alto = abajo - arriba;

        double maximo = 0;
        for (String clave : datos.keySet()) {
            if (datos.get(clave) > maximo) {
                maximo = datos.get(clave);
            }
        }
        if (maximo <= 0) {
            maximo = 1;
        }

        // ejes y lineas horizontales
        g2.drawString(ejeY, 10, arriba - 15);
        for (int k = 0; k <= 4; k++) {
            int yLinea = abajo - alto * k / 4;
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(izquierda, yLinea, derecha, yLinea);
            g2.setColor(Color.BLACK);
            g2.drawString(Formato.numero(maximo * k / 4), 10, yLinea + 4);
        }
        g2.drawLine(izquierda, arriba, izquierda, abajo);
        g2.drawLine(izquierda, abajo, derecha, abajo);

        // puntos y lineas
        int cantidad = datos.size();
        int espacio = (derecha - izquierda) / cantidad;
        int xAnterior = 0;
        int yAnterior = 0;
        int i = 0;
        g2.setStroke(new BasicStroke(2f));
        for (String clave : datos.keySet()) {
            double valor = datos.get(clave);
            int px = izquierda + i * espacio + espacio / 2;
            int py = abajo - (int) (valor / maximo * alto);

            g2.setColor(new Color(66, 133, 244));
            if (i > 0) {
                g2.drawLine(xAnterior, yAnterior, px, py);
            }
            g2.fillOval(px - 4, py - 4, 8, 8);

            g2.setColor(Color.BLACK);
            g2.drawString(Formato.numero(valor), px - 10, py - 10);
            g2.drawString(clave, px - 15, abajo + 18);

            xAnterior = px;
            yAnterior = py;
            i++;
        }
    }
}
