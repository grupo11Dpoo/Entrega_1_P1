package clubDeportivoSeneca.gui.graficas;

import java.awt.BorderLayout;

import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import clubDeportivoSeneca.gui.PanelBase;
import clubDeportivoSeneca.gui.PanelPendiente;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// pestaña de las graficas
public class PanelGraficas extends PanelBase implements ChangeListener {

    private static final long serialVersionUID = 1L;

    private JTabbedPane subpestanas;

    public PanelGraficas(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia);
        setLayout(new BorderLayout());

        subpestanas = new JTabbedPane();
        // Persona 1: cambiar por su panel de gráficas de equipo (resultados, estadísticas por jugador, asistencia)
        subpestanas.addTab("Equipos", new clubDeportivoSeneca.gui.equipos.PanelGraficasEquipos(club, usuario, persistencia));
        // graficas de jugadores individuales
        subpestanas.addTab("Jugadores individuales", new PanelGraficaJugador(club, usuario, persistencia));
        // Persona 3: cambiar por su panel de ingresos y la gráfica complementaria
        subpestanas.addTab("Ingresos", new PanelPendiente(club, usuario, persistencia, "Ingresos"));
        subpestanas.addTab("Complementaria", new PanelPendiente(club, usuario, persistencia, "Gráfica complementaria"));
        subpestanas.addChangeListener(this);
        add(subpestanas, BorderLayout.CENTER);
    }

    // al abrir la pestaña "Gráficas" se refresca la sub pestaña visible
    @Override
    public void refrescar() {
        PanelBase panel = (PanelBase) subpestanas.getSelectedComponent();
        panel.refrescar();
    }

    // al cambiar de sub pestaña la gráfica recarga sus filtros
    @Override
    public void stateChanged(ChangeEvent e) {
        refrescar();
    }
}
