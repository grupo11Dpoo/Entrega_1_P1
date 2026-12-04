package clubDeportivoSeneca.gui.graficas;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Map;

import javax.swing.JPanel;

//grafica de barras
public class GraficaBarras extends JPanel {

    private static final long serialVersionUID = 1L;
	private String titulo = "";
    private String ejeY = "";
    private Map<String, Double> datos = null;
    private Color[] colores = { new Color(66, 133, 244), new Color(219, 68, 55), new Color(244, 180, 0),
            new Color(15, 157, 88), new Color(171, 71, 188), new Color(0, 172, 193), new Color(255, 112, 67) };

    public GraficaBarras() {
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

        // donde se dibujan las barras
        int izquierda = 70;
        int derecha = getWidth() - 20;
        int arriba = 60;
        int abajo = getHeight() - 50;
        int alto = abajo - arriba;

        // Valor máximo (para la escala)
        double maximo = 0;
        for (String clave : datos.keySet()) {
            if (datos.get(clave) > maximo) {
                maximo = datos.get(clave);
            }
        }
        if (maximo <= 0) {
            maximo = 1;
        }

        // lineas horizontales y numeros del eje Y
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

        // barras
        int cantidad = datos.size();
        int espacio = (derecha - izquierda) / cantidad;
        int anchoBarra = espacio * 6 / 10;
        int i = 0;
        for (String clave : datos.keySet()) {
            double valor = datos.get(clave);
            int altoBarra = (int) (valor / maximo * alto);
            int xBarra = izquierda + i * espacio + (espacio - anchoBarra) / 2;

            g2.setColor(colores[i % colores.length]);
            g2.fillRect(xBarra, abajo - altoBarra, anchoBarra, altoBarra);

            g2.setColor(Color.BLACK);
            g2.drawString(Formato.numero(valor), xBarra, abajo - altoBarra - 5);
            g2.drawString(clave, xBarra, abajo + 18);
            i++;
        }
    }
}
