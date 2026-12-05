package clubDeportivoSeneca.gui.instalaciones;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.consola.MenuInstalaciones;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelInstalaciones extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelInstalaciones(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Instalaciones", lectura -> new MenuInstalaciones(club, usuario, persistencia, lectura).ejecutar(), "Listar instalaciones", "Registrar instalación", "Historial de reservas", "Crear reserva", "Cancelar reserva");
    }

}
