package clubDeportivoSeneca.gui.inventario;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.consola.MenuInventario;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelInventario extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelInventario(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Inventario", lectura -> new MenuInventario(club, usuario, persistencia, lectura).ejecutar(), "Ver stock", "Registrar artículo", "Reabastecer artículo", "Crear sugerencia", "Ver sugerencias", "Aprobar/rechazar sugerencia");
    }

}
