package clubDeportivoSeneca.gui.consultas;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.consola.MenuConsultas;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelReportes extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelReportes(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Consultas", lectura -> new MenuConsultas(club, usuario, persistencia, lectura).ejecutar(), "Resumen general", "Resultados", "Asistencia", "Rankings", "Historial de reservas", "Historial de entrenamientos", "Reporte de ventas");
    }
	

}
