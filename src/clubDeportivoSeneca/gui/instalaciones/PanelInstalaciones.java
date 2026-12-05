package clubDeportivoSeneca.gui.instalaciones;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;
import java.util.List;
import clubDeportivoSeneca.modelo.instalaciones.Instalacion;
import clubDeportivoSeneca.modelo.instalaciones.Reserva;

public class PanelInstalaciones extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelInstalaciones(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Instalaciones", "Listar instalaciones", "Registrar instalación", "Historial de reservas", "Crear reserva", "Cancelar reserva");
    }

    @Override
    protected void ejecutar(String opcion) throws Exception {
        try {
            switch (opcionAutorizada("MenuInstalaciones", opcion)) {
                case "1": List<Instalacion> instalaciones = club.getInventarioInstalaciones().getInstalaciones(); 
                if (instalaciones.isEmpty()) salida.println("No hay instalaciones.");
                else instalaciones.forEach(i -> salida.println(i.getId() + " | " + i.getDisciplina().getNombre() + " | capacidades=" + i.getCapacidadesPermitidas())); break;
                case "2": exigirAdmin(); crearInstalacion(); guardarSilencioso(); break;
                case "3": List<Reserva> reservas = club.getInventarioInstalaciones().getHistorial().getReservas(); 
                if (reservas.isEmpty()) salida.println("No hay reservas."); else reservas.forEach(salida::println); break;
                case "4": crearReserva(); guardarSilencioso(); break;
                case "5": exigirAdmin(); List<Reserva> activas = club.getInventarioInstalaciones().getHistorial().getReservas(); 
                if (activas.isEmpty()) throw new IllegalStateException("No hay reservas para cancelar."); Reserva r = elegir("Reserva a cancelar",activas,Object::toString); club.cancelarReserva(r); guardarSilencioso(); salida.println("Reserva cancelada."); break;
                case "0": return;
                default: salida.println("Opción no válida.");
            }
        } catch (Exception e) { error(e); }
    }

}
