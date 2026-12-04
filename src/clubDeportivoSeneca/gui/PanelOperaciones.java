package clubDeportivoSeneca.gui;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import javax.swing.*;
import clubDeportivoSeneca.consola.LecturaConsola;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelOperaciones extends PanelBase{
	private static final long serialVersionUID = 1L;
    private final JTextArea resultados = new JTextArea();
    public PanelOperaciones(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia,
            String titulo, Consumer<LecturaConsola> ejecutar, String... opciones) {
        super(club, usuario, persistencia);
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JPanel botones = new JPanel(new GridLayout(0,2,6,6));
        for (int i=0;i<opciones.length;i++) {
            String opcion = String.valueOf(i+1);
            JButton boton = new JButton(opciones[i]);
            boton.addActionListener(e -> ejecutarOperacion(ejecutar, opcion));
            botones.add(boton);
        }
        JPanel cabecera = new JPanel(new BorderLayout(5,5));
        cabecera.add(new JLabel(titulo), BorderLayout.NORTH);
        cabecera.add(botones, BorderLayout.CENTER);
        add(cabecera, BorderLayout.NORTH);
        resultados.setEditable(false);
        resultados.setLineWrap(true);
        resultados.setWrapStyleWord(true);
        add(new JScrollPane(resultados), BorderLayout.CENTER);
    }
    private void ejecutarOperacion(Consumer<LecturaConsola> ejecutar, String opcion) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream salida = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            LecturaConsola lectura = new LecturaConsola(InputStream.nullInputStream(), salida) {
                private boolean primera = true;
                @Override public String leer(String mensaje) {
                    if (primera) { primera=false; return opcion; }
                    String contexto = buffer.toString(StandardCharsets.UTF_8);
                    JTextArea detalle = new JTextArea(contexto, 8, 48);
                    detalle.setEditable(false); detalle.setLineWrap(true); detalle.setWrapStyleWord(true);
                    JTextField campo = mensaje.toLowerCase(java.util.Locale.ROOT).contains("contraseña") ? new JPasswordField(24) : new JTextField(24);
                    JPanel formulario = new JPanel(new BorderLayout(4,4));
                    formulario.add(new JScrollPane(detalle),BorderLayout.NORTH);
                    formulario.add(new JLabel(mensaje),BorderLayout.CENTER);
                    formulario.add(campo,BorderLayout.SOUTH);
                    int respuesta = JOptionPane.showConfirmDialog(PanelOperaciones.this, formulario,
                            "Datos de la operación", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                    if (respuesta != JOptionPane.OK_OPTION) throw new IllegalStateException("Operación cancelada.");
                    return campo.getText().trim();
                }
            };
            ejecutar.accept(lectura);
        } catch (RuntimeException ex) {
            mostrarError(ex.getMessage());
        } finally {
            resultados.setText(buffer.toString(StandardCharsets.UTF_8));
            resultados.setCaretPosition(0);
        }
    }

}
