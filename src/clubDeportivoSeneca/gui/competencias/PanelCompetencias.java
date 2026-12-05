package clubDeportivoSeneca.gui.competencias;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import clubDeportivoSeneca.gui.PanelBase;
import clubDeportivoSeneca.modelo.competencias.Ascun;
import clubDeportivoSeneca.modelo.competencias.Circuito;
import clubDeportivoSeneca.modelo.competencias.Fase;
import clubDeportivoSeneca.modelo.competencias.PartidoCompetencia;
import clubDeportivoSeneca.modelo.competencias.RequisitosInscripcionCircuito;
import clubDeportivoSeneca.modelo.competencias.TipoFase;
import clubDeportivoSeneca.modelo.competencias.TorneoCerros;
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

// Reemplaza a MenuCompetencias. Arriba: competencias. Abajo: sus partidos.
// El administrador puede crear competencias, inscribir equipos, crear partidos
// y registrar resultados. Todos pueden ver la clasificación.
public class PanelCompetencias extends PanelBase {

    private static final long serialVersionUID = 1L;

    private DefaultTableModel modeloCompetencias;
    private JTable tablaCompetencias;
    private DefaultTableModel modeloPartidos;
    private JTable tablaPartidos;

    public PanelCompetencias(ClubDeportivoSeneca club, Usuario usuarioActual, ArchivoPlano persistencia) {
        super(club, usuarioActual, persistencia);
        setLayout(new BorderLayout());

        modeloCompetencias = new DefaultTableModel(
                new String[] {"Nombre", "Tipo", "Deporte", "Categoría", "Temporada", "Equipos inscritos"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaCompetencias = new JTable(modeloCompetencias);
        JScrollPane arriba = new JScrollPane(tablaCompetencias);
        arriba.setBorder(BorderFactory.createTitledBorder("Competencias"));
        modeloPartidos = new DefaultTableModel(
                new String[] {"Competencia", "Fecha", "Equipo del club", "Rival", "Escenario", "Marcador", "Finalizado"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaPartidos = new JTable(modeloPartidos);
        JScrollPane abajo = new JScrollPane(tablaPartidos);
        abajo.setBorder(BorderFactory.createTitledBorder("Partidos de competencia"));

        JPanel centro = new JPanel(new GridLayout(2, 1));
        centro.add(arriba);
        centro.add(abajo);
        add(centro, BorderLayout.CENTER);

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if (usuarioActual instanceof Administrador) {
            JButton ascun = new JButton("Crear ASCUN");
            JButton cerros = new JButton("Crear Torneo de los Cerros");
            JButton inscribir = new JButton("Inscribir equipo");
            JButton partido = new JButton("Crear partido");
            JButton resultado = new JButton("Registrar resultado");
            ascun.addActionListener(e -> crearCompetencia(true));
            cerros.addActionListener(e -> crearCompetencia(false));
            inscribir.addActionListener(e -> inscribirEquipo());
            partido.addActionListener(e -> crearPartido());
            resultado.addActionListener(e -> registrarResultado());
            botones.add(ascun);
            botones.add(cerros);
            botones.add(inscribir);
            botones.add(partido);
            botones.add(resultado);
        }

        JButton clasificacion = new JButton("Ver clasificación");
        clasificacion.addActionListener(e -> verClasificacion());
        botones.add(clasificacion);
        add(botones, BorderLayout.SOUTH);

        refrescar();
    }

    @Override
    public void refrescar() {
        modeloCompetencias.setRowCount(0);
        for (Circuito c : club.getCircuitos()) {
            modeloCompetencias.addRow(new Object[] {
                c.getNombre(),
                c instanceof Ascun ? "ASCUN" : "Torneo de los Cerros",
                c.getDeporte().getNombre(),
                c.getCategoriaEdad().getNombreCategoria(),
                c.getTemporada(),
                c.getInscritos().size()
            });
        }
        modeloPartidos.setRowCount(0);
        for (PartidoCompetencia p : club.getPartidosCompetencia()) {
            String marcador = "-";
            if (p.isMarcadorRegistrado()) {
                marcador = p.getMarcadorLocal() + " - " + p.getMarcadorVisitante();
            }
            modeloPartidos.addRow(new Object[] {
                p.getCircuito().getNombre(),
                p.getFecha(),
                p.getEquipoLocal().getNombre(),
                p.getInstitucionRival(),
                p.getEscenario(),
                marcador,
                p.isFinalizado() ? "Sí" : "No"
            });
        }
    }


    private Circuito competenciaSeleccionada() {
        int fila = tablaCompetencias.getSelectedRow();
        if (fila < 0) {
            mostrarError("Selecciona una competencia en la tabla de arriba.");
            return null;
        }
        return club.getCircuitos().get(fila);
    }


    private void crearCompetencia(boolean esAscun) {
        JTextField nombre = new JTextField();
        JTextField organizador = new JTextField();
        JTextField temporada = new JTextField(String.valueOf(LocalDate.now().getYear()));
        JComboBox<String> deporte = new JComboBox<>(new String[] {"Fútbol", "Baloncesto", "Voleibol"});
        JComboBox<String> categoria = new JComboBox<>(new String[] {"Sub-13", "Sub-15", "Sub-17", "Mayores"});
        JTextField nominaMinima = new JTextField();
        JTextField fase = new JTextField("Fase de grupos");

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Nombre:"));
        formulario.add(nombre);
        formulario.add(new JLabel("Entidad organizadora:"));
        formulario.add(organizador);
        formulario.add(new JLabel("Temporada:"));
        formulario.add(temporada);
        formulario.add(new JLabel("Deporte:"));
        formulario.add(deporte);
        formulario.add(new JLabel("Categoría:"));
        formulario.add(categoria);
        formulario.add(new JLabel("Nómina mínima:"));
        formulario.add(nominaMinima);
        if (esAscun) {
            formulario.add(new JLabel("Fase inicial (opcional):"));
            formulario.add(fase);
        }

        String titulo = esAscun ? "Crear ASCUN" : "Crear Torneo de los Cerros";
        int r = JOptionPane.showConfirmDialog(this, formulario, titulo, JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            if (nombre.getText().isBlank()) {
                throw new Exception("El nombre no puede estar vacío.");
            }
            CategoriaEdad cat = crearCategoria(categoria.getSelectedIndex());
            RequisitosInscripcionCircuito requisitos =
                    new RequisitosInscripcionCircuito(Integer.parseInt(nominaMinima.getText().trim()), cat);
            DeporteDeConjunto dep = crearDeporte(deporte.getSelectedIndex());

            Circuito circuito;
            if (esAscun) {
                circuito = new Ascun(nombre.getText().trim(), organizador.getText().trim(),
                        temporada.getText().trim(), dep, cat, requisitos);
            } else {
                circuito = new TorneoCerros(nombre.getText().trim(), organizador.getText().trim(),
                        temporada.getText().trim(), dep, cat, requisitos);
            }
            club.registrarCircuito(circuito);
            if (esAscun && !fase.getText().isBlank()) {
                ((Ascun) circuito).crearFase(TipoFase.GRUPOS, fase.getText().trim());
            }
            guardar();
            refrescar();
            mostrarMensaje("Competencia registrada.");
        } catch (NumberFormatException ex) {
            mostrarError("La nómina mínima debe ser un número.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void inscribirEquipo() {
        Circuito circuito = competenciaSeleccionada();
        if (circuito == null) {
            return;
        }
        if (club.getEquipos().isEmpty()) {
            mostrarError("No hay equipos registrados.");
            return;
        }
        // 1. Elegir el equipo
        JComboBox<Equipo> comboEquipo = new JComboBox<>(club.getEquipos().toArray(new Equipo[0]));
        int r = JOptionPane.showConfirmDialog(this, comboEquipo,
                "Equipo a inscribir en " + circuito.getNombre(), JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        Equipo equipo = (Equipo) comboEquipo.getSelectedItem();

        // 2. Elegir la nómina entre los jugadores del equipo (todos vienen marcados)
        List<Jugador> jugadores = equipo.getJugadores();
        if (jugadores.isEmpty()) {
            mostrarError("El equipo no tiene jugadores inscritos.");
            return;
        }
        String[] nombres = new String[jugadores.size()];
        for (int i = 0; i < jugadores.size(); i++) {
            nombres[i] = jugadores.get(i).getLogin() + " - " + jugadores.get(i).getNombre();
        }
        JList<String> lista = new JList<>(nombres);
        lista.setSelectionInterval(0, nombres.length - 1);
        JPanel panelNomina = new JPanel(new BorderLayout());
        panelNomina.add(new JLabel("Nómina (Ctrl + clic para quitar o agregar):"), BorderLayout.NORTH);
        panelNomina.add(new JScrollPane(lista), BorderLayout.CENTER);

        r = JOptionPane.showConfirmDialog(this, panelNomina, "Nómina de " + equipo.getNombre(),
                JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        List<Jugador> nomina = new java.util.ArrayList<>();
        for (int i : lista.getSelectedIndices()) {
            nomina.add(jugadores.get(i));
        }
        try {
            club.inscribirEquipoEnCompetencia(circuito, equipo, nomina);
            guardar();
            refrescar();
            mostrarMensaje("Equipo inscrito en la competencia.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }


    private void crearPartido() {
        Circuito circuito = competenciaSeleccionada();
        if (circuito == null) {
            return;
        }
        if (club.getEquipos().isEmpty()) {
            mostrarError("No hay equipos registrados.");
            return;
        }
        try {
            // En ASCUN el partido va dentro de una fase; si no hay, se crea una
            Ascun ascun = null;
            JComboBox<String> comboFase = null;
            if (circuito instanceof Ascun a) {
                ascun = a;
                if (ascun.getFase().isEmpty()) {
                    ascun.crearFase(TipoFase.GRUPOS, "Fase de grupos");
                }
                String[] fases = new String[ascun.getFase().size()];
                for (int i = 0; i < fases.length; i++) {
                    fases[i] = ascun.getFase().get(i).getNombre();
                }
                comboFase = new JComboBox<>(fases);
            }

            JComboBox<Equipo> local = new JComboBox<>(club.getEquipos().toArray(new Equipo[0]));
            JTextField rival = new JTextField();
            JTextField escenario = new JTextField();
            JTextField fecha = new JTextField(LocalDate.now().toString());

            JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
            formulario.add(new JLabel("Equipo del club:"));
            formulario.add(local);
            formulario.add(new JLabel("Institución rival:"));
            formulario.add(rival);
            formulario.add(new JLabel("Escenario:"));
            formulario.add(escenario);
            formulario.add(new JLabel("Fecha (AAAA-MM-DD):"));
            formulario.add(fecha);
            if (comboFase != null) {
                formulario.add(new JLabel("Fase:"));
                formulario.add(comboFase);
            }

            int r = JOptionPane.showConfirmDialog(this, formulario,
                    "Nuevo partido en " + circuito.getNombre(), JOptionPane.OK_CANCEL_OPTION);
            if (r != JOptionPane.OK_OPTION) {
                return;
            }
            PartidoCompetencia partido = new PartidoCompetencia(LocalDate.parse(fecha.getText().trim()),
                    (Equipo) local.getSelectedItem(), rival.getText().trim(), escenario.getText().trim(), circuito);
            if (ascun != null) {
                Fase fase = ascun.getFase().get(comboFase.getSelectedIndex());
                fase.agregarPartido(partido);
            }
            club.registrarPartidoCompetencia(partido);
            guardar();
            refrescar();
            mostrarMensaje("Partido de competencia registrado.");
        } catch (DateTimeParseException ex) {
            mostrarError("La fecha debe tener el formato AAAA-MM-DD.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void registrarResultado() {
        int fila = tablaPartidos.getSelectedRow();
        if (fila < 0) {
            mostrarError("Selecciona un partido en la tabla de abajo.");
            return;
        }
        PartidoCompetencia partido = club.getPartidosCompetencia().get(fila);

        JTextField marcadorLocal = new JTextField();
        JTextField marcadorRival = new JTextField();
        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel(partido.getEquipoLocal().getNombre() + ":"));
        formulario.add(marcadorLocal);
        formulario.add(new JLabel(partido.getInstitucionRival() + ":"));
        formulario.add(marcadorRival);

        int r = JOptionPane.showConfirmDialog(this, formulario, "Registrar resultado", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            partido.registrarMarcador(Integer.parseInt(marcadorLocal.getText().trim()),
                    Integer.parseInt(marcadorRival.getText().trim()));
            partido.finalizarPartido();
            if (partido.getCircuito() instanceof TorneoCerros torneo) {
                torneo.registrarResultado(partido);
            }
            guardar();
            refrescar();
            mostrarMensaje("Resultado registrado y partido finalizado.");
        } catch (NumberFormatException ex) {
            mostrarError("El marcador debe ser un número.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void verClasificacion() {
        Circuito circuito = competenciaSeleccionada();
        if (circuito == null) {
            return;
        }
        List<String> clasificacion = circuito.calcularClasificacion();
        if (clasificacion.isEmpty()) {
            mostrarMensaje("Todavía no hay resultados para calcular una clasificación.");
            return;
        }
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < clasificacion.size(); i++) {
            texto.append(i + 1).append(". ").append(clasificacion.get(i)).append("\n");
        }
        JOptionPane.showMessageDialog(this, texto.toString(), "Clasificación de " + circuito.getNombre(),
                JOptionPane.INFORMATION_MESSAGE);
    }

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
}