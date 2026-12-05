package clubDeportivoSeneca.gui.equipos;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import clubDeportivoSeneca.gui.PanelBase;
import clubDeportivoSeneca.modelo.deportes.Baloncesto;
import clubDeportivoSeneca.modelo.deportes.CategoriaEdad;
import clubDeportivoSeneca.modelo.deportes.DeporteDeConjunto;
import clubDeportivoSeneca.modelo.deportes.Futbol;
import clubDeportivoSeneca.modelo.deportes.Voleibol;
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.modelo.usuario.Jugador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;


public class PanelEquipos extends PanelBase {

    private static final long serialVersionUID = 1L;

    private DefaultTableModel modelo;
    private JTable tabla;

    public PanelEquipos(ClubDeportivoSeneca club, Usuario usuarioActual, ArchivoPlano persistencia) {
        super(club, usuarioActual, persistencia);
        setLayout(new BorderLayout());

      
        String[] columnas = {"Nombre", "Deporte", "Categoría", "Miembros", "Cupo", "Activo"};
        modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        
        if (usuarioActual instanceof Administrador) {
            JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton crear = new JButton("Crear equipo");
            JButton inscribir = new JButton("Inscribir jugador");
            JButton baja = new JButton("Dar de baja");
            crear.addActionListener(e -> crearEquipo());
            inscribir.addActionListener(e -> inscribirJugador());
            baja.addActionListener(e -> darDeBaja());
            botones.add(crear);
            botones.add(inscribir);
            botones.add(baja);
            add(botones, BorderLayout.SOUTH);
        }

        refrescar();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        for (Equipo equipo : club.getEquipos()) {
            modelo.addRow(new Object[] {
                equipo.getNombre(),
                equipo.getDeporte().getNombre(),
                equipo.getCategoriaEdad().getNombreCategoria(),
                equipo.getMiembros().size(),
                equipo.getCupoMaximo(),
                equipo.isActivo() ? "Sí" : "No"
            });
        }
    }

    // Devuelve el equipo de la fila seleccionada, o null si no hay ninguna
    private Equipo equipoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Selecciona un equipo de la tabla.");
            return null;
        }
        return club.getEquipos().get(fila);
    }

    private void crearEquipo() {
        JTextField nombre = new JTextField();
        JComboBox<String> deporte = new JComboBox<>(new String[] {"Fútbol", "Baloncesto", "Voleibol"});
        JComboBox<String> categoria = new JComboBox<>(new String[] {"Sub-13", "Sub-15", "Sub-17", "Mayores"});
        JTextField cupo = new JTextField();

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Nombre:"));
        formulario.add(nombre);
        formulario.add(new JLabel("Deporte:"));
        formulario.add(deporte);
        formulario.add(new JLabel("Categoría:"));
        formulario.add(categoria);
        formulario.add(new JLabel("Cupo máximo:"));
        formulario.add(cupo);

        int r = JOptionPane.showConfirmDialog(this, formulario, "Crear equipo", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            if (nombre.getText().isBlank()) {
                throw new Exception("El nombre no puede estar vacío.");
            }
            int cupoMaximo = Integer.parseInt(cupo.getText().trim());
            club.crearEquipo(nombre.getText().trim(), crearDeporte(deporte.getSelectedIndex()),
                    crearCategoria(categoria.getSelectedIndex()), cupoMaximo);
            guardar();
            refrescar();
            mostrarMensaje("Equipo creado.");
        } catch (NumberFormatException ex) {
            mostrarError("El cupo debe ser un número.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    // Mismos valores que usaba la consola
    private DeporteDeConjunto crearDeporte(int opcion) throws Exception {
        if (opcion == 0) {
            return new Futbol("Fútbol", 7, true);
        } else if (opcion == 1) {
            return new Baloncesto("Baloncesto", 5, false);
        }
        return new Voleibol("Voleibol", 6, false);
    }

    private CategoriaEdad crearCategoria(int opcion) throws Exception {
        if (opcion == 0) {
            return new CategoriaEdad("Sub-13", 0, 13);
        } else if (opcion == 1) {
            return new CategoriaEdad("Sub-15", 14, 15);
        } else if (opcion == 2) {
            return new CategoriaEdad("Sub-17", 16, 17);
        }
        return new CategoriaEdad("Mayores", 18, 100);
    }

    private void inscribirJugador() {
        Equipo equipo = equipoSeleccionado();
        if (equipo == null) {
            return;
        }
        List<Jugador> jugadores = club.consultarJugadoresActivos();
        if (jugadores.isEmpty()) {
            mostrarError("No hay jugadores activos.");
            return;
        }
        // Mostramos "login - nombre" porque Jugador no tiene toString
        String[] opciones = new String[jugadores.size()];
        for (int i = 0; i < jugadores.size(); i++) {
            opciones[i] = jugadores.get(i).getLogin() + " - " + jugadores.get(i).getNombre();
        }
        JComboBox<String> jugador = new JComboBox<>(opciones);
        JTextField posicion = new JTextField();
        JTextField camiseta = new JTextField();

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Jugador:"));
        formulario.add(jugador);
        formulario.add(new JLabel("Posición:"));
        formulario.add(posicion);
        formulario.add(new JLabel("Número de camiseta:"));
        formulario.add(camiseta);

        int r = JOptionPane.showConfirmDialog(this, formulario,
                "Inscribir jugador en " + equipo.getNombre(), JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            int numero = Integer.parseInt(camiseta.getText().trim());
            club.inscribirJugadorEnEquipo(equipo, jugadores.get(jugador.getSelectedIndex()),
                    posicion.getText().trim(), numero);
            guardar();
            refrescar();
            mostrarMensaje("Jugador inscrito.");
        } catch (NumberFormatException ex) {
            mostrarError("La camiseta debe ser un número.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void darDeBaja() {
        Equipo equipo = equipoSeleccionado();
        if (equipo == null) {
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "¿Dar de baja a " + equipo.getNombre() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            club.darBajaEquipo(equipo);
            guardar();
            refrescar();
        }
    }
}