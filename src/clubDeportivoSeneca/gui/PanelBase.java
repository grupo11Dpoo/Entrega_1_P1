package clubDeportivoSeneca.gui;

import java.io.IOException;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// encargado de guardar el club, el usuario con sesión y la persistencia.
public class PanelBase extends JPanel {

    private static final long serialVersionUID = 1L;
	protected ClubDeportivoSeneca club;
    protected Usuario usuarioActual;
    protected ArchivoPlano persistencia;

    public PanelBase(ClubDeportivoSeneca club, Usuario usuarioActual, ArchivoPlano persistencia) {
        this.club = club;
        this.usuarioActual = usuarioActual;
        this.persistencia = persistencia;
    }

    // recarga los datos de cada panel
    public void refrescar() {
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    public void guardar() {
        try {
            persistencia.guardar(club);
        } catch (IOException e) {
            mostrarError("No se pudo guardar: " + e.getMessage());
        }
    }
}
