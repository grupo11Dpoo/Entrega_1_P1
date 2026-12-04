package clubDeportivoSeneca.gui;

import javax.swing.JLabel;

import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// panel para los modulos que todavia no se han hecho.
public class PanelPendiente extends PanelBase {

    private static final long serialVersionUID = 1L;

	public PanelPendiente(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia, String modulo) {
        super(club, usuario, persistencia);
        add(new JLabel("Módulo " + modulo + ": pendiente"));
    }
}
