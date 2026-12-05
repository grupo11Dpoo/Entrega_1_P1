package clubDeportivoSeneca.gui.turnos;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;
import java.util.List;
import clubDeportivoSeneca.modelo.turnos.SolicitudCambioTurno;
public class PanelTurnos extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelTurnos(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Turnos", "Listar turnos", "Asignar turno", "Verificar mínimos", "Listar solicitudes", "Solicitar cambio", "Aprobar/rechazar solicitud");
    }

    @Override
    protected void ejecutar(String opcion) throws Exception {
        try {
            switch (opcionAutorizada("MenuTurnos", opcion)) {
                case "1": 
                	if (club.getGestorTurnos().getTurnos().isEmpty()) salida.println("No hay turnos."); 
                	else club.getGestorTurnos().getTurnos().forEach(t -> salida.println(t.getEmpleado().getLogin() + " | " + t.getFecha() + " | " + t.getHoraInicio() + "-" + t.getHoraFin())); break;
                case "2": asignarTurno(); break;
                case "3": boolean cumple = club.getGestorTurnos().cumpleMinimos(fecha("Fecha (AAAA-MM-DD): ")); salida.println(cumple ? "Se cumplen los mínimos de personal." : "No se cumplen los mínimos: se requieren 2 entrenadores y 1 fisioterapeuta por franja."); break;
                case "4": if (club.getGestorTurnos().getSolicitudes().isEmpty()) salida.println("No hay solicitudes."); 
                else club.getGestorTurnos().getSolicitudes().forEach(s -> salida.println(s.getEmpleado().getLogin() + " | " + s.getEstado() + " | nueva fecha=" + s.getNuevaFecha())); break;
                case "5": solicitarCambioTurno(); guardarSilencioso(); break;
                case "6": exigirAdmin(); List<SolicitudCambioTurno> solicitudes = club.getGestorTurnos().getSolicitudes(); 
                if(solicitudes.isEmpty()) 
                	throw new IllegalStateException("No hay solicitudes."); 
                SolicitudCambioTurno sol = elegir("Solicitud",solicitudes,s -> s.getEmpleado().getLogin()+" | "+s.getEstado()+" | "+s.getNuevaFecha()); String resp=decision("Decisión"); 
                if(resp.equals("Aprobar")) salida.println(club.getGestorTurnos().aprobarCambio(sol) ? "Cambio aprobado." : "Cambio rechazado porque incumple las reglas."); 
                else if(resp.equals("Rechazar")) { club.getGestorTurnos().rechazarCambio(sol); salida.println("Cambio rechazado."); } 
                else throw new IllegalArgumentException("Respuesta no válida."); guardarSilencioso(); break;
                case "0": return;
                default: salida.println("Opción no válida.");
            }
        } catch (Exception e) { error(e); }
    }

}
