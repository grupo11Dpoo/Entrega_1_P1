package clubDeportivoSeneca.gui.ventas;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.consola.MenuVentas;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelVentas extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelVentas(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Ventas", lectura -> new MenuVentas(club, usuario, persistencia, lectura).ejecutar(), "Listar ventas", "Venta de artículos deportivos", "Venta de cafetería", "Reporte por fechas", "Reporte por rubro");
    }

}
