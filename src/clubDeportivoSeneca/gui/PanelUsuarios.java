package clubDeportivoSeneca.gui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.modelo.usuario.Entrenador;
import clubDeportivoSeneca.modelo.usuario.Fisioterapeuta;
import clubDeportivoSeneca.modelo.usuario.Jugador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// pestaña de usuarios
public class PanelUsuarios extends PanelBase implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JTextArea areaLista;
    private JButton botonJugador;
    private JButton botonEntrenador;
    private JButton botonFisio;
    private JButton botonBaja;

    public PanelUsuarios(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia);
        setLayout(new BorderLayout());

        areaLista = new JTextArea();
        areaLista.setEditable(false);
        add(new JScrollPane(areaLista), BorderLayout.CENTER);

        if (usuarioActual instanceof Administrador) {
            JPanel botones = new JPanel();
            botonJugador = new JButton("Crear jugador");
            botonEntrenador = new JButton("Crear entrenador");
            botonFisio = new JButton("Crear fisioterapeuta");
            botonBaja = new JButton("Dar de baja jugador");
            botonJugador.addActionListener(this);
            botonEntrenador.addActionListener(this);
            botonFisio.addActionListener(this);
            botonBaja.addActionListener(this);
            botones.add(botonJugador);
            botones.add(botonEntrenador);
            botones.add(botonFisio);
            botones.add(botonBaja);
            add(botones, BorderLayout.SOUTH);
        }
        refrescar();
    }
// vuelve a escribir la lista de usuarios
    @Override
    public void refrescar() {
        StringBuilder texto = new StringBuilder();
        for (Usuario u : club.getUsuarios().values()) {
            texto.append(u.getClass().getSimpleName()).append(" | ").append(u.getLogin());
            if (u instanceof Jugador) {
                Jugador j = (Jugador) u;
                texto.append(" | ").append(j.getNombre()).append(" | activo=").append(j.isActivo());
            }
            texto.append("\n");
        }
        areaLista.setText(texto.toString());
        areaLista.setCaretPosition(0);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == botonJugador) {
                crearJugador();
           
            } else if (e.getSource() == botonEntrenador) {
                crearEntrenador();
            
            } else if (e.getSource() == botonFisio) {
                crearFisioterapeuta();
            
            } else if (e.getSource() == botonBaja) {
                darDeBajaJugador();
            }
        } catch (Exception ex) {
            mostrarError(Dialogos.mensajeDe(ex));
        }
    }

    private void crearJugador() throws Exception {
        String login = Dialogos.pedirTexto(this, "Login:");
        if (login == null) {return;
        
        }
        String password = Dialogos.pedirTexto(this, "Contraseña:");
        
        if (password == null) {
        	return;
        }
        String nombre = Dialogos.pedirTexto(this, "Nombre:");
        
        if (nombre == null) {
        	return;
        }
        String fecha = Dialogos.pedirTexto(this, "Nacimiento (AAAA-MM-DD):");
       
        if (fecha == null) {
        	return;
        }

        club.crearJugador(login, password, nombre, LocalDate.parse(fecha));
        guardar();
        refrescar();
        mostrarMensaje("Jugador creado.");
    }

    private void crearEntrenador() throws Exception {
        String login = Dialogos.pedirTexto(this, "Login:");
        if (login == null) return;
        String password = Dialogos.pedirTexto(this, "Contraseña:");
        if (password == null) return;
        String nombre = Dialogos.pedirTexto(this, "Nombre:");
        if (nombre == null) return;
        String codigo = Dialogos.pedirTexto(this, "Código de descuento:");
        if (codigo == null) return;

        club.registrarUsuario(new Entrenador(login, password, nombre, codigo));
        guardar();
        refrescar();
        mostrarMensaje("Entrenador creado.");
    }

    private void crearFisioterapeuta() throws Exception {
        String login = Dialogos.pedirTexto(this, "Login:");
        if (login == null) return;
        String password = Dialogos.pedirTexto(this, "Contraseña:");
        if (password == null) return;
        String nombre = Dialogos.pedirTexto(this, "Nombre:");
        if (nombre == null) return;
        String codigo = Dialogos.pedirTexto(this, "Código de descuento:");
        if (codigo == null) return;

        club.registrarUsuario(new Fisioterapeuta(login, password, nombre, codigo));
        guardar();
        refrescar();
        mostrarMensaje("Fisioterapeuta creado.");
    }

    private void darDeBajaJugador() throws Exception {
        List<Jugador> jugadores = club.consultarJugadoresActivos();
        if (jugadores.isEmpty()) {
            mostrarError("No hay jugadores activos.");
            return;
        }
        String[] textos = new String[jugadores.size()];
        for (int i = 0; i < jugadores.size(); i++) {
            textos[i] = jugadores.get(i).getLogin() + " | " + jugadores.get(i).getNombre();
        }
        int posicion = Dialogos.elegir(this, "¿A qué jugador das de baja?", textos);
        if (posicion < 0) return;

        club.darBajaJugador(jugadores.get(posicion));
        guardar();
        refrescar();
        mostrarMensaje("Jugador dado de baja.");
    }
}
