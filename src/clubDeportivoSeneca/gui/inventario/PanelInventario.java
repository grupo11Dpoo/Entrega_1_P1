package clubDeportivoSeneca.gui.inventario;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;
import java.util.List;
import java.util.Map;
import clubDeportivoSeneca.modelo.inventario.Articulo;
import clubDeportivoSeneca.modelo.inventario.InventarioArticulos;
import clubDeportivoSeneca.modelo.inventario.SugerenciaProducto;
import clubDeportivoSeneca.modelo.inventario.TipoSugerencia;
import clubDeportivoSeneca.modelo.usuario.Empleado;

public class PanelInventario extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelInventario(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Inventario", "Ver stock", "Registrar artículo", "Reabastecer artículo", "Crear sugerencia", "Ver sugerencias", "Aprobar/rechazar sugerencia");
    }

    @Override
    protected void ejecutar(String opcion) throws Exception {
        try {
            switch (opcionAutorizada("MenuInventario", opcion)) {
                case "1": Map<String, Map<Articulo, Integer>> stock = club.getInventarioArticulos().getStock(); 
                if (stock.isEmpty()) salida.println("Inventario vacío."); 
                else stock.forEach((ubicacion, articulos) -> articulos.forEach((a, cantidad) -> salida.println(ubicacion + " | " + a.getNombre() + " | precio=$" + a.getPrecio() + " | cantidad=" + cantidad))); break;
                case "2": exigirAdmin(); Articulo articulo = new Articulo(leer("Nombre: "), leer("Categoría: "), entero("Precio en pesos: ")); club.registrarArticulo(articulo, entero("Cantidad inicial: ")); guardarSilencioso(); salida.println("Artículo registrado."); break;
                case "3": exigirAdmin(); Articulo a = elegirArticulo(); club.getInventarioArticulos().reabastecer(a, entero("Cantidad a agregar: "), InventarioArticulos.UBICACION_TIENDA); guardarSilencioso(); salida.println("Stock actualizado."); break;
                case "4": List<Empleado> emps = club.getEmpleados(); 
                if (emps.isEmpty()) 
                	throw new IllegalStateException("No hay empleados."); Empleado autor = usuarioActual instanceof Empleado e ? e : elegir("Empleado",emps,Empleado::getLogin); TipoSugerencia tipo = elegirTipoSugerencia(); SugerenciaProducto sug = new SugerenciaProducto(autor, leer("Nombre del producto sugerido: "), leer("Descripción: "), tipo); club.registrarSugerencia(sug); guardarSilencioso(); salida.println("Sugerencia registrada."); break;
                case "5": 
                	if (club.getSugerencias().isEmpty()) salida.println("No hay sugerencias."); 
                	else club.getSugerencias().forEach(s -> salida.println(s.getNombre() + " | " + s.getTipo() + " | " + s.getEstado() + " | empleado=" + s.getEmpleado().getLogin())); break;
                case "6": exigirAdmin(); 
                if (club.getSugerencias().isEmpty()) 
                	throw new IllegalStateException("No hay sugerencias."); List<SugerenciaProducto> sugerencias = club.getSugerencias(); SugerenciaProducto s = elegir("Sugerencia",sugerencias,x->x.getNombre()+" ("+x.getEstado()+")"); String decision = decision("Decisión"); if (decision.equals("Aprobar")) s.aprobar(); else if (decision.equals("Rechazar")) s.rechazar(); else throw new IllegalArgumentException("Decisión no válida."); guardarSilencioso(); salida.println("Sugerencia actualizada."); break;
                case "0": return;
                default: salida.println("Opción no válida.");
            }
        } catch (Exception e) { error(e); }
    }

}
