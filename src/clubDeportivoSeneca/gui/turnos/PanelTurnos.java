package clubDeportivoSeneca.gui.turnos;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.consola.MenuTurnos;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelTurnos extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelTurnos(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Turnos", lectura -> new MenuTurnos(club, usuario, persistencia, lectura).ejecutar(), "Listar turnos", "Asignar turno", "Verificar mínimos", "Listar solicitudes", "Solicitar cambio", "Aprobar/rechazar solicitud");
    }

}
