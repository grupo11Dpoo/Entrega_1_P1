package clubDeportivoSeneca.gui.equipos;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import clubDeportivoSeneca.gui.PanelBase;
import clubDeportivoSeneca.gui.graficas.GraficaBarras;
import clubDeportivoSeneca.gui.graficas.GraficaLineas;
import clubDeportivoSeneca.gui.graficas.GraficaPastel;
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.servicio.estadisticas.EstadisticasEquipos;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelGraficasEquipos extends PanelBase {

    private static final long serialVersionUID = 1L;

    private EstadisticasEquipos estadisticas;

    private JComboBox<Equipo> comboEquipo;
    private JComboBox<String> comboTipo;
    private JComboBox<String> comboEstadistica;

    private GraficaPastel pastel;
    private GraficaBarras barras;
    private GraficaLineas lineas;

    private boolean cargando = false;

    public PanelGraficasEquipos(ClubDeportivoSeneca club, Usuario usuarioActual, ArchivoPlano persistencia) {
        super(club, usuarioActual, persistencia);
        estadisticas = new EstadisticasEquipos(club);
        setLayout(new BorderLayout());

        comboEquipo = new JComboBox<>();
        comboTipo = new JComboBox<>(EstadisticasEquipos.tiposCompetencia());
        comboEstadistica = new JComboBox<>();

        JPanel filtros = new JPanel();
        filtros.add(new JLabel("Equipo:"));
        filtros.add(comboEquipo);
        filtros.add(new JLabel("Competencia:"));
        filtros.add(comboTipo);
        filtros.add(new JLabel("Estadística:"));
        filtros.add(comboEstadistica);
        add(filtros, BorderLayout.NORTH);

        pastel = new GraficaPastel();
        barras = new GraficaBarras();
        lineas = new GraficaLineas();
        JPanel filaArriba = new JPanel(new GridLayout(1, 2, 10, 0));
        filaArriba.add(pastel);
        filaArriba.add(lineas);
        JPanel graficas = new JPanel(new GridLayout(2, 1, 0, 10));
        graficas.add(filaArriba);
        graficas.add(barras);
        add(graficas, BorderLayout.CENTER);

        // Cada vez que cambia un filtro se actualizan las gráficas
        comboEquipo.addActionListener(e -> {
            if (!cargando) {
                cargarEstadisticas();
                actualizar();
            }
        });
        comboTipo.addActionListener(e -> {
            if (!cargando) {
                actualizar();
            }
        });
        comboEstadistica.addActionListener(e -> {
            if (!cargando) {
                actualizar();
            }
        });

        refrescar();
    }

    @Override
    public void refrescar() {
        cargando = true;
        Equipo anterior = (Equipo) comboEquipo.getSelectedItem();
        comboEquipo.removeAllItems();
        for (Equipo e : club.getEquipos()) {
            comboEquipo.addItem(e);
        }
        if (anterior != null && club.getEquipos().contains(anterior)) {
            comboEquipo.setSelectedItem(anterior);
        }
        cargando = false;
        cargarEstadisticas();
        actualizar();
    }

    private void cargarEstadisticas() {
        cargando = true;
        comboEstadistica.removeAllItems();
        Equipo equipo = (Equipo) comboEquipo.getSelectedItem();
        if (equipo != null) {
            for (String s : EstadisticasEquipos.estadisticasDisponibles(equipo.getDeporte())) {
                comboEstadistica.addItem(s);
            }
        }
        cargando = false;
    }

    private void actualizar() {
        Equipo equipo = (Equipo) comboEquipo.getSelectedItem();
        if (equipo == null) {
            return;
        }
        String tipo = (String) comboTipo.getSelectedItem();
        String estadistica = (String) comboEstadistica.getSelectedItem();
        try {
            pastel.setDatos("Resultados de " + equipo.getNombre(), estadisticas.resultados(equipo, tipo));
            if (estadistica != null) {
                barras.setDatos(estadistica + " por jugador", estadistica,
                        estadisticas.estadisticaPorJugador(equipo, estadistica, tipo));
            }
            lineas.setDatos("Asistencia a entrenamientos", "% asistencia",
                    estadisticas.asistenciaPorSemana(equipo));
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }
}