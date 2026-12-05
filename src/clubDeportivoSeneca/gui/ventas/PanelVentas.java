package clubDeportivoSeneca.gui.ventas;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;
import java.time.LocalDate;
import clubDeportivoSeneca.modelo.usuario.Administrador;

public class PanelVentas extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelVentas(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Ventas", "Listar ventas", "Venta de artículos deportivos", "Venta de cafetería", "Reporte por fechas", "Reporte por rubro");
    }

    @Override
    protected void ejecutar(String opcion) throws Exception {
        try {
            switch (opcionAutorizada("MenuVentas", opcion)) {
                case "1": 
                	if (club.getVentas().isEmpty()) salida.println("No hay ventas."); 
                	else club.getVentas().forEach(v -> salida.println(v.getFecha() + " | " + v.getRubro() + " | comprador=" + v.getComprador().getLogin() + " | total=$" + v.getPrecioTotal() + " | finalizada=" + v.isFinalizada())); break;
                case "2": ventaTienda(); break;
                case "3": ventaCafeteria(); break;
                case "4": LocalDate desde = fecha("Desde (AAAA-MM-DD): "); LocalDate hasta = fecha("Hasta (AAAA-MM-DD): "); club.consultarVentas(desde, hasta).forEach(v -> salida.println(v.getFecha()+" | "+v.getRubro()+" | $"+v.getPrecioTotal())); break;
                case "5": 
                	if (usuarioActual instanceof Administrador admin) admin.reporteVentas(salida); 
                else salida.println("Solo el administrador puede consultar el reporte consolidado."); break;
                case "0": return;
                default: salida.println("Opción no válida.");
            }
        } catch (Exception e) { error(e); }
    }
    
}