package clubDeportivoSeneca.gui.entrenamientos;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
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
import clubDeportivoSeneca.modelo.entrenamiento.Asistencia;
import clubDeportivoSeneca.modelo.entrenamiento.Entrenamiento;
import clubDeportivoSeneca.modelo.entrenamiento.EstadoAsistencia;
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.instalaciones.Instalacion;
import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.modelo.usuario.Entrenador;
import clubDeportivoSeneca.modelo.usuario.Jugador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelEntrenamientos extends PanelBase {

    private static final long serialVersionUID = 1L;

    private DefaultTableModel modeloEntrenamientos;
    private JTable tablaEntrenamientos;
    private DefaultTableModel modeloConvocados;
    private JTable tablaConvocados;

    public PanelEntrenamientos(ClubDeportivoSeneca club, Usuario usuarioActual, ArchivoPlano persistencia) {
        super(club, usuarioActual, persistencia);
        setLayout(new BorderLayout());
        modeloEntrenamientos = new DefaultTableModel(new String[] {"Fecha", "Hora", "Duración (min)",
                "Entrenador", "Instalación", "Equipo", "Convocados", "% Asistencia"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaEntrenamientos = new JTable(modeloEntrenamientos);
        tablaEntrenamientos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarConvocados();
            }
        });
        JScrollPane arriba = new JScrollPane(tablaEntrenamientos);
        arriba.setBorder(BorderFactory.createTitledBorder("Entrenamientos"));

        modeloConvocados = new DefaultTableModel(new String[] {"Jugador", "Asistencia", "Nota", "Comentario"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaConvocados = new JTable(modeloConvocados);
        JScrollPane abajo = new JScrollPane(tablaConvocados);
        abajo.setBorder(BorderFactory.createTitledBorder("Convocados del entrenamiento seleccionado"));

        JPanel centro = new JPanel(new GridLayout(2, 1));
        centro.add(arriba);
        centro.add(abajo);
        add(centro, BorderLayout.CENTER);

        if (usuarioActual instanceof Administrador) {
            JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton planear = new JButton("Planear entrenamiento");
            JButton convocar = new JButton("Convocar equipo");
            JButton asistencia = new JButton("Registrar asistencia");
            JButton evaluacion = new JButton("Registrar evaluación");
            planear.addActionListener(e -> planear());
            convocar.addActionListener(e -> convocarEquipo());
            asistencia.addActionListener(e -> registrarAsistencia());
            evaluacion.addActionListener(e -> registrarEvaluacion());
            botones.add(planear);
            botones.add(convocar);
            botones.add(asistencia);
            botones.add(evaluacion);
            add(botones, BorderLayout.SOUTH);
        }

        refrescar();
    }

    @Override
    public void refrescar() {
        int seleccionado = tablaEntrenamientos.getSelectedRow();
        modeloEntrenamientos.setRowCount(0);
        for (Entrenamiento e : club.getEntrenamientos()) {
            modeloEntrenamientos.addRow(new Object[] {
                e.getFecha(),
                e.getHora(),
                e.getDuracionMinutos(),
                e.getEntrenador().getLogin(),
                e.getInstalacion() == null ? "-" : e.getInstalacion().getId(),
                e.getEquipoConvocado() == null ? "-" : e.getEquipoConvocado().getNombre(),
                e.getConvocados().size(),
                String.format("%.0f%%", e.getPorcentajeAsistencia())
            });
        }
        // Se mantiene la fila que estaba seleccionada
        if (seleccionado >= 0 && seleccionado < modeloEntrenamientos.getRowCount()) {
            tablaEntrenamientos.setRowSelectionInterval(seleccionado, seleccionado);
        }
        cargarConvocados();
    }

    private void cargarConvocados() {
        modeloConvocados.setRowCount(0);
        int fila = tablaEntrenamientos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Entrenamiento entrenamiento = club.getEntrenamientos().get(fila);
        for (Jugador j : entrenamiento.getConvocados()) {
            Asistencia a = entrenamiento.getAsistenciaDe(j);
            String estado = "Sin registrar";
            String nota = "-";
            String comentario = "-";
            if (a != null) {
                estado = a.getEstado().toString();
                if (a.tieneEvaluacion()) {
                    nota = String.valueOf(a.getEvaluacion().getNota());
                    comentario = a.getEvaluacion().getComentario();
                }
            }
            modeloConvocados.addRow(new Object[] {j.getLogin() + " - " + j.getNombre(), estado, nota, comentario});
        }
    }

    private Entrenamiento entrenamientoSeleccionado() {
        int fila = tablaEntrenamientos.getSelectedRow();
        if (fila < 0) {
            mostrarError("Selecciona un entrenamiento en la tabla de arriba.");
            return null;
        }
        return club.getEntrenamientos().get(fila);
    }

    private Jugador convocadoSeleccionado(Entrenamiento entrenamiento) {
        int fila = tablaConvocados.getSelectedRow();
        if (fila < 0) {
            mostrarError("Selecciona un jugador en la tabla de convocados.");
            return null;
        }
        return entrenamiento.getConvocados().get(fila);
    }

    private void planear() {
        List<Entrenador> entrenadores = new ArrayList<>();
        for (Usuario u : club.getUsuarios().values()) {
            if (u instanceof Entrenador e) {
                entrenadores.add(e);
            }
        }
        if (entrenadores.isEmpty()) {
            mostrarError("Primero registra un entrenador.");
            return;
        }
        List<Instalacion> instalaciones = club.getInventarioInstalaciones().getInstalaciones();
        if (instalaciones.isEmpty()) {
            mostrarError("No hay instalaciones. Registra una primero.");
            return;
        }
        String[] nombresEntrenadores = new String[entrenadores.size()];
        for (int i = 0; i < entrenadores.size(); i++) {
            nombresEntrenadores[i] = entrenadores.get(i).getLogin();
        }
        String[] nombresInstalaciones = new String[instalaciones.size()];
        for (int i = 0; i < instalaciones.size(); i++) {
            nombresInstalaciones[i] = instalaciones.get(i).getId() + " - "
                    + instalaciones.get(i).getDisciplina().getNombre();
        }
        JComboBox<String> entrenador = new JComboBox<>(nombresEntrenadores);
        JComboBox<String> instalacion = new JComboBox<>(nombresInstalaciones);
        JTextField fecha = new JTextField(LocalDate.now().toString());
        JTextField hora = new JTextField("16:00");
        JTextField duracion = new JTextField("90");

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Entrenador:"));
        formulario.add(entrenador);
        formulario.add(new JLabel("Instalación:"));
        formulario.add(instalacion);
        formulario.add(new JLabel("Fecha (AAAA-MM-DD):"));
        formulario.add(fecha);
        formulario.add(new JLabel("Hora (HH:MM):"));
        formulario.add(hora);
        formulario.add(new JLabel("Duración (minutos):"));
        formulario.add(duracion);

        int r = JOptionPane.showConfirmDialog(this, formulario, "Planear entrenamiento", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            club.planearEntrenamiento(entrenadores.get(entrenador.getSelectedIndex()),
                    LocalDate.parse(fecha.getText().trim()), LocalTime.parse(hora.getText().trim()),
                    Integer.parseInt(duracion.getText().trim()), instalaciones.get(instalacion.getSelectedIndex()));
            guardar();
            refrescar();
            mostrarMensaje("Entrenamiento planeado.");
        } catch (DateTimeParseException ex) {
            mostrarError("Revisa el formato de la fecha (AAAA-MM-DD) y la hora (HH:MM).");
        } catch (NumberFormatException ex) {
            mostrarError("La duración debe ser un número.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void convocarEquipo() {
        Entrenamiento entrenamiento = entrenamientoSeleccionado();
        if (entrenamiento == null) {
            return;
        }
        if (club.getEquipos().isEmpty()) {
            mostrarError("No hay equipos registrados.");
            return;
        }
        JComboBox<Equipo> equipo = new JComboBox<>(club.getEquipos().toArray(new Equipo[0]));
        int r = JOptionPane.showConfirmDialog(this, equipo, "Equipo a convocar", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            entrenamiento.convocarEquipo((Equipo) equipo.getSelectedItem());
            guardar();
            refrescar();
            mostrarMensaje("Equipo convocado.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void registrarAsistencia() {
        Entrenamiento entrenamiento = entrenamientoSeleccionado();
        if (entrenamiento == null) {
            return;
        }
        Jugador jugador = convocadoSeleccionado(entrenamiento);
        if (jugador == null) {
            return;
        }
        JComboBox<EstadoAsistencia> estado = new JComboBox<>(EstadoAsistencia.values());
        int r = JOptionPane.showConfirmDialog(this, estado, "Asistencia de " + jugador.getNombre(),
                JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            entrenamiento.registrarAsistencia(jugador, (EstadoAsistencia) estado.getSelectedItem());
            guardar();
            refrescar();
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void registrarEvaluacion() {
        Entrenamiento entrenamiento = entrenamientoSeleccionado();
        if (entrenamiento == null) {
            return;
        }
        Jugador jugador = convocadoSeleccionado(entrenamiento);
        if (jugador == null) {
            return;
        }
        JComboBox<Integer> nota = new JComboBox<>(new Integer[] {1, 2, 3, 4, 5});
        JTextField comentario = new JTextField();
        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Nota (1-5):"));
        formulario.add(nota);
        formulario.add(new JLabel("Comentario:"));
        formulario.add(comentario);

        int r = JOptionPane.showConfirmDialog(this, formulario, "Evaluación de " + jugador.getNombre(),
                JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            entrenamiento.registrarEvaluacion(jugador, (Integer) nota.getSelectedItem(), comentario.getText().trim());
            guardar();
            refrescar();
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }
}