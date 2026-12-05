package clubDeportivoSeneca.gui.graficas;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import clubDeportivoSeneca.gui.PanelBase;
import clubDeportivoSeneca.modelo.individual.PartidoIndividual;
import clubDeportivoSeneca.modelo.individual.Ranking;
import clubDeportivoSeneca.modelo.individual.RegistroRanking;
import clubDeportivoSeneca.modelo.usuario.Jugador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// graficas de un jugador de disciplina individual
public class PanelGraficaJugador extends PanelBase implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JComboBox<String> comboJugador;
    private JComboBox<String> comboDisciplina;
    private JButton botonMostrar;
    private GraficaPastel pastel;
    private GraficaLineas lineas;

    // jugadores en el mismo orden que sus textos
    private List<Jugador> jugadores = new ArrayList<Jugador>();

    public PanelGraficaJugador(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia);
        setLayout(new BorderLayout());

        // filtros
        JPanel arriba = new JPanel();
        comboJugador = new JComboBox<String>();
        comboDisciplina = new JComboBox<String>();
        comboDisciplina.addItem("Tenis");
        comboDisciplina.addItem("Pádel");
        comboDisciplina.addItem("Tenis de mesa");
        botonMostrar = new JButton("Mostrar");
        botonMostrar.addActionListener(this);
        arriba.add(new JLabel("Jugador:"));
        arriba.add(comboJugador);
        arriba.add(new JLabel("Disciplina:"));
        arriba.add(comboDisciplina);
        arriba.add(botonMostrar);
        add(arriba, BorderLayout.NORTH);

        // graficas
        pastel = new GraficaPastel();
        lineas = new GraficaLineas();
        JPanel centro = new JPanel(new GridLayout(1, 2, 10, 0));
        centro.add(pastel);
        centro.add(lineas);
        add(centro, BorderLayout.CENTER);

        cargarJugadores();
    }

    // recarga los jugadores por si hay nuevos
    @Override
    public void refrescar() {
        cargarJugadores();
    }

    private void cargarJugadores() {
        Jugador anterior = null;
        if (comboJugador.getSelectedIndex() >= 0 && comboJugador.getSelectedIndex() < jugadores.size()) {
            anterior = jugadores.get(comboJugador.getSelectedIndex());
        }
        jugadores = new ArrayList<Jugador>(club.consultarJugadoresActivos());
        comboJugador.removeAllItems();
        for (Jugador j : jugadores) {
            comboJugador.addItem(j.getLogin() + " | " + j.getNombre());
        }
        if (anterior != null && jugadores.contains(anterior)) {
            comboJugador.setSelectedIndex(jugadores.indexOf(anterior));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        
    	if (e.getSource() == botonMostrar) {
            int posicion = comboJugador.getSelectedIndex();
            
            if (posicion < 0) {
                pastel.setDatos("Resultados", new LinkedHashMap<String, Double>());
                lineas.setDatos("Ranking ELO", "Puntaje", new LinkedHashMap<String, Double>());
                return;
            }
            
            Jugador jugador = jugadores.get(posicion);
            String disciplina = (String) comboDisciplina.getSelectedItem();

            pastel.setDatos("Resultados de " + jugador.getNombre() + " (" + disciplina + ")",
                    crearDatosPastel(jugador, disciplina));
            lineas.setDatos("Ranking ELO de " + jugador.getNombre() + " (" + disciplina + ")", "Puntaje",
                    crearDatosRanking(jugador, disciplina));
        }
    }

    // victorias y derrotas del jugador en la disciplina
    private Map<String, Double> crearDatosPastel(Jugador jugador, String disciplina) {
        int victorias = 0;
        int derrotas = 0;

        for (PartidoIndividual p : club.getPartidosIndividuales()) {
            if (p.isFinalizado() && p.getDisciplina().getNombre().equals(disciplina)) {
                boolean participa;
                boolean gano;
                if (p.esDobles()) {

                    boolean enA = jugador == p.getJugador1() || jugador == p.getJugador3();
                    boolean enB = jugador == p.getJugador2() || jugador == p.getJugador4();
                    boolean ganaA = p.getGanador() == p.getJugador1() || p.getGanador() == p.getJugador3();
                    participa = enA || enB;
                    gano = (enA && ganaA) || (enB && !ganaA);
                } else {
                    participa = jugador == p.getJugador1() || jugador == p.getJugador2();
                    gano = p.getGanador() == jugador;
                }

                if (participa) {
                    if (gano) {
                        victorias++;
                    } else {
                        derrotas++;
                    }
                }
            }
        }

        Map<String, Double> datos = new LinkedHashMap<String, Double>();
        datos.put("Victorias", (double) victorias);
        datos.put("Derrotas", (double) derrotas);
        return datos;
    }

    // un punto por semana con el último puntaje ELO de esa semana
    private Map<String, Double> crearDatosRanking(Jugador jugador, String disciplina) {
        Map<String, Double> datos = new LinkedHashMap<String, Double>();

        Ranking ranking = null;
        for (Ranking r : club.getRankings()) {
            if (r.getJugador() == jugador && r.getDisciplina().getNombre().equals(disciplina)) {
                ranking = r;
            }
        }
        
        if (ranking == null) {
            return datos;
        }

        // semanas ordenadas de la mas antigua a la mas reciente
        TreeMap<LocalDate, Integer> porSemana = new TreeMap<LocalDate, Integer>();
        for (RegistroRanking registro : ranking.getHistorial()) {
            LocalDate lunes = registro.getFecha().with(DayOfWeek.MONDAY);
            porSemana.put(lunes, registro.getPuntaje());
        }
        for (LocalDate lunes : porSemana.keySet()) {
            datos.put(lunes.getDayOfMonth() + "/" + lunes.getMonthValue(), (double) porSemana.get(lunes));
        }
        return datos;
    }
}
