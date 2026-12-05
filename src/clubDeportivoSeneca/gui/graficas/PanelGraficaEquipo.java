package clubDeportivoSeneca.gui.graficas;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import clubDeportivoSeneca.gui.PanelBase;
import clubDeportivoSeneca.modelo.competencias.PartidoCompetencia;
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.partidos.PartidoInterno;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// grafica de pastel con las victorias, derrotas y empates de un equipo
public class PanelGraficaEquipo extends PanelBase implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JComboBox<Equipo> comboEquipo;
    private JButton botonMostrar;
    private GraficaPastel pastel;

    public PanelGraficaEquipo(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia);
        setLayout(new BorderLayout());

        // filtro y boton
        JPanel arriba = new JPanel();
        comboEquipo = new JComboBox<Equipo>();
        cargarEquipos();
        botonMostrar = new JButton("Mostrar");
        botonMostrar.addActionListener(this);
        arriba.add(new JLabel("Equipo:"));
        arriba.add(comboEquipo);
        arriba.add(botonMostrar);
        add(arriba, BorderLayout.NORTH);

        // grafica
        pastel = new GraficaPastel();
        add(pastel, BorderLayout.CENTER);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == botonMostrar) {
            Equipo equipo = (Equipo) comboEquipo.getSelectedItem();
            if (equipo == null) {
                pastel.setDatos("Resultados", new LinkedHashMap<String, Double>());
            } else {
                pastel.setDatos("Resultados de " + equipo.getNombre(), crearDatos(equipo));
            }
        }
    }

    // se llama al abrir la pestaña para que aparezcan los equipos nuevos
    @Override
    public void refrescar() {
        cargarEquipos();
    }

    private void cargarEquipos() {
        comboEquipo.removeAllItems();
        for (Equipo e : club.consultarEquiposActivos(null, null)) {
            comboEquipo.addItem(e);
        }
    }

    private Map<String, Double> crearDatos(Equipo equipo) {
        Map<String, Double> datos = new LinkedHashMap<String, Double>();

        int victorias = 0;
        int derrotas = 0;
        int empates = 0;

        // partidos internos
        for (PartidoInterno p : club.getPartidosInternos()) {
            if (!p.isMarcadorRegistrado()) {
                continue;
            }
            int propio;
            int rival;
            if (p.getEquipoLocal().equals(equipo)) {
                propio = p.getMarcadorLocal();
                rival = p.getMarcadorVisitante();
            } else if (p.getEquipoVisitante().equals(equipo)) {
                propio = p.getMarcadorVisitante();
                rival = p.getMarcadorLocal();
            } else {
                continue;
            }
            if (propio > rival) {
                victorias++;
            } else if (propio < rival) {
                derrotas++;
            } else {
                empates++;
            }
        }

        // partidos de competencia
        for (PartidoCompetencia p : club.getPartidosCompetencia()) {
            if (p.isMarcadorRegistrado() && p.getEquipoLocal().equals(equipo)) {
                if (p.getMarcadorLocal() > p.getMarcadorVisitante()) {
                    victorias++;
                } else if (p.getMarcadorLocal() < p.getMarcadorVisitante()) {
                    derrotas++;
                } else {
                    empates++;
                }
            }
        }

        datos.put("Victorias", (double) victorias);
        datos.put("Derrotas", (double) derrotas);
        datos.put("Empates", (double) empates);
        return datos;
    }
}
