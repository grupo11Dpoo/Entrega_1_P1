package clubDeportivoSeneca.gui.partidos;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.partidos.PartidoInterno;
import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;


public class PanelPartidosInternos extends PanelBase {

    private static final long serialVersionUID = 1L;

    private DefaultTableModel modelo;
    private JTable tabla;

    public PanelPartidosInternos(ClubDeportivoSeneca club, Usuario usuarioActual, ArchivoPlano persistencia) {
        super(club, usuarioActual, persistencia);
        setLayout(new BorderLayout());

        // Tabla con los partidos (opción 1 del menú de consola)
        String[] columnas = {"Fecha", "Deporte", "Local", "Visitante", "Marcador", "Finalizado"};
        modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Botones solo para el administrador
        if (usuarioActual instanceof Administrador) {
            JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton crear = new JButton("Crear partido");
            JButton marcador = new JButton("Registrar marcador y finalizar");
            crear.addActionListener(e -> crearPartido());
            marcador.addActionListener(e -> registrarMarcador());
            botones.add(crear);
            botones.add(marcador);
            add(botones, BorderLayout.SOUTH);
        }

        refrescar();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        for (PartidoInterno p : club.getPartidosInternos()) {
            String marcador = "-";
            if (p.isMarcadorRegistrado()) {
                marcador = p.getMarcadorLocal() + " - " + p.getMarcadorVisitante();
            }
            modelo.addRow(new Object[] {
                p.getFecha(),
                p.getDeporte().getNombre(),
                p.getEquipoLocal().getNombre(),
                p.getEquipoVisitante().getNombre(),
                marcador,
                p.isFinalizado() ? "Sí" : "No"
            });
        }
    }

    private void crearPartido() {
        if (club.getEquipos().size() < 2) {
            mostrarError("Se necesitan al menos dos equipos.");
            return;
        }
        // Equipo sí tiene toString, así que el combo muestra "nombre (deporte, categoría)"
        JComboBox<Equipo> local = new JComboBox<>(club.getEquipos().toArray(new Equipo[0]));
        JComboBox<Equipo> visitante = new JComboBox<>(club.getEquipos().toArray(new Equipo[0]));
        visitante.setSelectedIndex(1);
        JTextField fecha = new JTextField(LocalDate.now().toString());

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Equipo local:"));
        formulario.add(local);
        formulario.add(new JLabel("Equipo visitante:"));
        formulario.add(visitante);
        formulario.add(new JLabel("Fecha (AAAA-MM-DD):"));
        formulario.add(fecha);

        int r = JOptionPane.showConfirmDialog(this, formulario, "Crear partido interno", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Equipo equipoLocal = (Equipo) local.getSelectedItem();
            Equipo equipoVisitante = (Equipo) visitante.getSelectedItem();
            if (equipoLocal == equipoVisitante) {
                throw new Exception("Debes elegir dos equipos distintos.");
            }
            PartidoInterno partido = new PartidoInterno(LocalDate.parse(fecha.getText().trim()),
                    equipoLocal.getDeporte(), equipoLocal, equipoVisitante);
            club.registrarPartidoInterno(partido);
            guardar();
            refrescar();
            mostrarMensaje("Partido creado.");
        } catch (DateTimeParseException ex) {
            mostrarError("La fecha debe tener el formato AAAA-MM-DD.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void registrarMarcador() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Selecciona un partido de la tabla.");
            return;
        }
        PartidoInterno partido = club.getPartidosInternos().get(fila);

        JTextField golesLocal = new JTextField();
        JTextField golesVisitante = new JTextField();
        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel(partido.getEquipoLocal().getNombre() + ":"));
        formulario.add(golesLocal);
        formulario.add(new JLabel(partido.getEquipoVisitante().getNombre() + ":"));
        formulario.add(golesVisitante);

        int r = JOptionPane.showConfirmDialog(this, formulario, "Registrar marcador", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            partido.registrarMarcador(Integer.parseInt(golesLocal.getText().trim()),
                    Integer.parseInt(golesVisitante.getText().trim()));
            partido.finalizarPartido();
            guardar();
            refrescar();
            mostrarMensaje("Marcador registrado y partido finalizado.");
        } catch (NumberFormatException ex) {
            mostrarError("El marcador debe ser un número.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }
}