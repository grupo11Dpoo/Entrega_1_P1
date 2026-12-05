package clubDeportivoSeneca.gui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import clubDeportivoSeneca.modelo.deportes.DeporteIndividual;
import clubDeportivoSeneca.modelo.deportes.Padel;
import clubDeportivoSeneca.modelo.deportes.Tenis;
import clubDeportivoSeneca.modelo.deportes.TenisMesa;
import clubDeportivoSeneca.modelo.individual.EstadisticaIndividual;
import clubDeportivoSeneca.modelo.individual.EstadisticaTMesa;
import clubDeportivoSeneca.modelo.individual.EstadisticaTyP;
import clubDeportivoSeneca.modelo.individual.NivelJugador;
import clubDeportivoSeneca.modelo.individual.PartidoIndividual;
import clubDeportivoSeneca.modelo.individual.Ranking;
import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.modelo.usuario.Jugador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// pestaña de deportes individuales
public class PanelIndividuales extends PanelBase implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JTextArea areaTexto;
    private JButton botonPartidos;
    private JButton botonRankings;
    private JButton botonCrearRanking;
    private JButton botonNivel;
    private JButton botonCrearPartido;
    private JButton botonResultado;

    // que se esta mostrando en el area de texto, si partidos o rankings
    private String vista = "partidos";

    public PanelIndividuales(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia);
        setLayout(new BorderLayout());

        areaTexto = new JTextArea();
        areaTexto.setEditable(false);
        add(new JScrollPane(areaTexto), BorderLayout.CENTER);

        JPanel botones = new JPanel();
        botonPartidos = new JButton("Ver partidos");
        botonRankings = new JButton("Ver rankings");
        botonPartidos.addActionListener(this);
        botonRankings.addActionListener(this);
        botones.add(botonPartidos);
        botones.add(botonRankings);

        if (usuarioActual instanceof Administrador) {
            botonCrearRanking = new JButton("Crear ranking ELO");
            botonNivel = new JButton("Asignar nivel");
            botonCrearPartido = new JButton("Crear partido");
            botonResultado = new JButton("Registrar resultado");
            botonCrearRanking.addActionListener(this);
            botonNivel.addActionListener(this);
            botonCrearPartido.addActionListener(this);
            botonResultado.addActionListener(this);
            botones.add(botonCrearRanking);
            botones.add(botonNivel);
            botones.add(botonCrearPartido);
            botones.add(botonResultado);
        }
        add(botones, BorderLayout.SOUTH);
        refrescar();
    }

    // vuelve a escribir lo que se está mostrando
    @Override
    public void refrescar() {
        if (vista.equals("rankings")) {
            mostrarRankings();
        } else {
            mostrarPartidos();
        }
    }

    private void mostrarPartidos() {
        vista = "partidos";
        if (club.getPartidosIndividuales().isEmpty()) {
            areaTexto.setText("No hay partidos individuales.");
            return;
        }
        StringBuilder texto = new StringBuilder();
        for (PartidoIndividual p : club.getPartidosIndividuales()) {
            texto.append(describir(p)).append("\n");
        }
        areaTexto.setText(texto.toString());
        areaTexto.setCaretPosition(0);
    }

    private void mostrarRankings() {
        vista = "rankings";
        if (club.getRankings().isEmpty()) {
            areaTexto.setText("No hay rankings.");
            return;
        }
        StringBuilder texto = new StringBuilder();
        for (Ranking r : club.getRankings()) {
            texto.append(r.getJugador().getLogin()).append(" | ")
                    .append(r.getDisciplina().getNombre()).append(" | ELO=")
                    .append(r.getPuntaje()).append("\n");
        }
        areaTexto.setText(texto.toString());
        areaTexto.setCaretPosition(0);
    }

    private String describir(PartidoIndividual p) {
        String texto = p.getFecha() + " | " + p.getDisciplina().getNombre() + " | "
                + (p.esDobles() ? "Dobles" : "Individual") + " | ";
        List<Jugador> participantes = p.getParticipantes();
        
        for (int i = 0; i < participantes.size(); i++) {
            if (i > 0) {
                texto = texto + " vs ";
            }
            texto = texto + participantes.get(i).getLogin();
        }
        if (p.isFinalizado()) {
            texto = texto + " | Ganador: " + p.getGanador().getLogin();
        } else {
            texto = texto + " | pendiente";
        }
        return texto;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == botonPartidos) {
                mostrarPartidos();
            
            } else if (e.getSource() == botonRankings) {
                mostrarRankings();
            
            } else if (e.getSource() == botonCrearRanking) {
                crearRanking();
            
            } else if (e.getSource() == botonNivel) {
                asignarNivel();
            
            } else if (e.getSource() == botonCrearPartido) {
                crearPartido();
            
            } else if (e.getSource() == botonResultado) {
                registrarResultado();
            }
        } catch (Exception ex) {
            mostrarError(Dialogos.mensajeDe(ex));
        }
    }

    // acciones

    private void crearRanking() throws Exception {
        Jugador jugador = elegirJugador("Jugador del ranking:");
        if (jugador == null) {
        	return;
        }
        DeporteIndividual disciplina = elegirDisciplina();
        
        if (disciplina == null) {
        	return;
        }

        Ranking ranking = new Ranking(jugador, disciplina);
        club.registrarRanking(ranking);
        guardar();
        refrescar();
        mostrarMensaje("Ranking creado con ELO inicial " + ranking.getPuntaje());
    }

    private void asignarNivel() throws Exception {
        Jugador jugador = elegirJugador("Jugador:");
        if (jugador == null) {
        	return;
        }
        DeporteIndividual disciplina = elegirDisciplina();
        
        if (disciplina == null) {
        	return;
        }
        NivelJugador nivel = elegirNivel();
        
        if (nivel == null) {
        	return;
        }

        jugador.asignarNivel(disciplina, nivel);
        guardar();
        mostrarMensaje("Nivel asignado.");
    }

    private void crearPartido() throws Exception {
        String texto = Dialogos.pedirTexto(this, "Fecha (AAAA-MM-DD):", LocalDate.now().toString());
        
        if (texto == null) {
        	return;
        }
        LocalDate fecha = LocalDate.parse(texto);

        DeporteIndividual disciplina = elegirDisciplina();
        
        if (disciplina == null) {
        	return;
        }
        int modalidad = Dialogos.elegir(this, "Modalidad:", new String[] { "Individual", "Dobles" });
        
        if (modalidad < 0) {
        	return;
        }
        boolean dobles = modalidad == 1;

        Jugador j1 = elegirJugador("Jugador 1 (equipo A):");
        if (j1 == null) {
        	return;
        }
        Jugador j2 = elegirJugador("Jugador 2 (equipo B):");
        
        if (j2 == null) {
        	return;
        }

        PartidoIndividual partido;
        if (dobles) {
            Jugador j3 = elegirJugador("Jugador 3 (compañero del jugador 1):");
            
            if (j3 == null) {
            	return;
            }
            Jugador j4 = elegirJugador("Jugador 4 (compañero del jugador 2):");
            
            if (j4 == null) {
            	return;
            }
            partido = new PartidoIndividual(fecha, disciplina, j1, j2, j3, j4);
        } else {
            partido = new PartidoIndividual(fecha, disciplina, j1, j2);
        }
        club.registrarPartidoIndividual(partido);
        guardar();
        refrescar();
        mostrarMensaje("Partido creado.");
    }

    private void registrarResultado() throws Exception {
        // los partidos que todavía no tienen resultado
        List<PartidoIndividual> pendientes = new ArrayList<PartidoIndividual>();
        
        for (PartidoIndividual p : club.getPartidosIndividuales()) {
            if (!p.isFinalizado()) {
                pendientes.add(p);
            }
        }
        
        if (pendientes.isEmpty()) {
            mostrarError("No hay partidos pendientes de resultado.");
            return;
        }
        
        String[] textos = new String[pendientes.size()];
        
        for (int i = 0; i < pendientes.size(); i++) {
            textos[i] = describir(pendientes.get(i));
        }
        
        int posicion = Dialogos.elegir(this, "¿A qué partido le registras el resultado?", textos);
        
        if (posicion < 0) {
        	return;
        }
        PartidoIndividual partido = pendientes.get(posicion);

        // ganador (participantes 1 y 3 son equipo A, 2 y 4 son equipo B)
        List<Jugador> jugadores = partido.getParticipantes();
        String[] opcionesGanador = new String[jugadores.size()];
        
        for (int i = 0; i < jugadores.size(); i++) {
            opcionesGanador[i] = jugadores.get(i).getLogin() + (i % 2 == 0 ? " (equipo A)" : " (equipo B)");
        }
        
        int posGanador = Dialogos.elegir(this, "Elige un integrante del equipo ganador:", opcionesGanador);
       
        if (posGanador < 0) {
        	return;
        }
        Jugador ganador = jugadores.get(posGanador);

        // estadisticas de cada participante
        boolean tenisMesa = partido.getDisciplina() instanceof TenisMesa;
        
        List<EstadisticaIndividual> datos = new ArrayList<EstadisticaIndividual>();
        
        for (Jugador jugador : jugadores) {
            EstadisticaIndividual estadistica = pedirEstadistica(jugador, tenisMesa);
            
            if (estadistica == null) {
            	return;
            }
            datos.add(estadistica);
        }

        // registra el resultado y actualiza el ELO
        if (partido.esDobles()) {
            partido.registrarResultado(ganador, datos.get(0), datos.get(1), datos.get(2), datos.get(3));
            Ranking r1 = buscarOCrearRanking(jugadores.get(0), partido.getDisciplina());
            Ranking r2 = buscarOCrearRanking(jugadores.get(1), partido.getDisciplina());
            Ranking r3 = buscarOCrearRanking(jugadores.get(2), partido.getDisciplina());
            Ranking r4 = buscarOCrearRanking(jugadores.get(3), partido.getDisciplina());
            partido.actualizarRankings(r1, r2, r3, r4);
        
        } else {
            partido.registrarResultado(ganador, datos.get(0), datos.get(1));
            Ranking r1 = buscarOCrearRanking(jugadores.get(0), partido.getDisciplina());
            Ranking r2 = buscarOCrearRanking(jugadores.get(1), partido.getDisciplina());
            partido.actualizarRankings(r1, r2);
        }
        guardar();
        refrescar();
        mostrarMensaje("Resultado registrado y ELO actualizado.");
    }

    // ayudas

    private EstadisticaIndividual pedirEstadistica(Jugador jugador, boolean tenisMesa) throws Exception {
        JTextField sets = new JTextField("0");
        JTextField segundo = new JTextField("0");
        JTextField aces = new JTextField("0");
        JTextField errores = new JTextField("0");

        Object[] campos;
        if (tenisMesa) {
            campos = new Object[] { "Sets:", sets, "Puntos:", segundo };
        } else {
            campos = new Object[] { "Sets:", sets, "Games:", segundo, "Aces:", aces,
                    "Errores no forzados:", errores };
        }
        int respuesta = JOptionPane.showConfirmDialog(this, campos,
                "Estadísticas de " + jugador.getLogin(), JOptionPane.OK_CANCEL_OPTION);
        if (respuesta != JOptionPane.OK_OPTION) {
            return null;
        }
        int numSets = Integer.parseInt(sets.getText().trim());
        int numSegundo = Integer.parseInt(segundo.getText().trim());
        if (tenisMesa) {
            return new EstadisticaTMesa(jugador, numSets, numSegundo);
        }
        int numAces = Integer.parseInt(aces.getText().trim());
        int numErrores = Integer.parseInt(errores.getText().trim());
        return new EstadisticaTyP(jugador, numSets, numSegundo, numAces, numErrores);
    }

    private Ranking buscarOCrearRanking(Jugador jugador, DeporteIndividual disciplina) throws Exception {
        for (Ranking r : club.getRankings()) {
            if (r.getJugador().equals(jugador) && r.getDisciplina().equals(disciplina)) {
                return r;
            }
        }
        Ranking nuevo = new Ranking(jugador, disciplina);
        club.registrarRanking(nuevo);
        return nuevo;
    }

    //jugador elegido
    private Jugador elegirJugador(String mensaje) throws Exception {
        List<Jugador> jugadores = club.consultarJugadoresActivos();
        
        if (jugadores.isEmpty()) {
            throw new Exception("No hay jugadores activos.");
        }
        String[] textos = new String[jugadores.size()];
        
        for (int i = 0; i < jugadores.size(); i++) {
            textos[i] = jugadores.get(i).getLogin() + " | " + jugadores.get(i).getNombre();
        }
        int posicion = Dialogos.elegir(this, mensaje, textos);
        
        if (posicion < 0) {
            return null;
        }
        return jugadores.get(posicion);
    }

    //disciplina elegida
    private DeporteIndividual elegirDisciplina() throws Exception {
        int posicion = Dialogos.elegir(this, "Disciplina:", new String[] { "Tenis", "Pádel", "Tenis de mesa" });
       
        if (posicion == 0) {
            return new Tenis("Tenis", 4);
        
        } else if (posicion == 1) {
            return new Padel("Pádel", 3);
        
        } else if (posicion == 2) {
            return new TenisMesa("Tenis de mesa", 6);
        
        }
        return null;
    }

    //nivel elegido
    private NivelJugador elegirNivel() {
        NivelJugador[] niveles = NivelJugador.values();
        String[] textos = new String[niveles.length];
       
        for (int i = 0; i < niveles.length; i++) {
            textos[i] = niveles[i].toString();
        }
        int posicion = Dialogos.elegir(this, "Nivel:", textos);
        
        if (posicion < 0) {
            return null;
        }
        return niveles[posicion];
    }
}
