package clubDeportivoSeneca.gui.graficas;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Map;

import javax.swing.JPanel;

// grafica de pastel
public class GraficaPastel extends JPanel {

    private static final long serialVersionUID = 1L;
	private String titulo = "";
    private Map<String, Double> datos = null;
    private Color[] colores = { new Color(66, 133, 244), new Color(219, 68, 55), new Color(244, 180, 0),
            new Color(15, 157, 88), new Color(171, 71, 188), new Color(0, 172, 193), new Color(255, 112, 67) };

    public GraficaPastel() {
        setBackground(Color.WHITE);
    }

 // vuelve a dibujar cuando cambian los datos
    public void setDatos(String titulo, Map<String, Double> datos) {
        this.titulo = titulo;
        this.datos = datos;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // titulo
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString(titulo, 20, 28);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // suma total
        double total = 0;
        if (datos != null) {
            for (String clave : datos.keySet()) {
                total = total + datos.get(clave);
            }
        }
        if (total <= 0) {
            g2.drawString("Sin datos para mostrar", getWidth() / 2 - 70, getHeight() / 2);
            return;
        }

        // el circulo ocupa la izquierda y la leyenda la derecha
        int diametro = Math.min(getWidth() - 260, getHeight() - 80);
        if (diametro < 50) {
            diametro = 50;
        }
        int x = 30;
        int y = 50;

        double acumulado = 0;
        int i = 0;
        int yLeyenda = 70;
        for (String clave : datos.keySet()) {
            double valor = datos.get(clave);
            int anguloInicio = (int) Math.round(acumulado / total * 360);
            int anguloFin = (int) Math.round((acumulado + valor) / total * 360);

            g2.setColor(colores[i % colores.length]);
            g2.fillArc(x, y, diametro, diametro, anguloInicio, anguloFin - anguloInicio);

            // leyenda
            g2.fillRect(x + diametro + 30, yLeyenda - 11, 14, 14);
            g2.setColor(Color.BLACK);
            double porcentaje = valor / total * 100;
            g2.drawString(clave + ": " + Formato.numero(valor) + " (" + String.format("%.1f", porcentaje) + "%)",
                    x + diametro + 50, yLeyenda);

            acumulado = acumulado + valor;
            yLeyenda = yLeyenda + 24;
            i++;
        }
    }
}
