package clubDeportivoSeneca.gui.consultas;

import clubDeportivoSeneca.gui.PanelOperaciones;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;
import clubDeportivoSeneca.modelo.usuario.Administrador;

public class PanelReportes extends PanelOperaciones {
    private static final long serialVersionUID = 1L;
    public PanelReportes(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club, usuario, persistencia, "Consultas", "Resumen general", "Resultados", "Asistencia", "Rankings", "Historial de reservas", "Historial de entrenamientos", "Reporte de ventas");
    }

    @Override
    protected void ejecutar(String opcion) throws Exception {
        switch (opcion) {
            case "1":
                salida.println("Usuarios: " + club.getUsuarios().size() + " | jugadores activos: " + club.consultarJugadoresActivos().size());
                salida.println("Equipos: " + club.getEquipos().size() + " | competencias: " + club.getCircuitos().size());
                salida.println("Partidos internos: " + club.getPartidosInternos().size() + " | partidos de competencia: " + club.getPartidosCompetencia().size() + " | partidos individuales: " + club.getPartidosIndividuales().size());
                salida.println("Instalaciones: " + club.getInventarioInstalaciones().getInstalaciones().size() + " | reservas: " + club.getInventarioInstalaciones().getHistorial().getReservas().size());
                salida.println("Entrenamientos: " + club.getEntrenamientos().size() + " | turnos: " + club.getGestorTurnos().getTurnos().size() + " | ventas: " + club.getVentas().size()); break;
            case "2": 
            	if (usuarioActual instanceof Administrador admin) admin.reporteResultados(salida); 
            	else salida.println("Reporte disponible solo para el administrador."); break;
            case "3": 
            	if (usuarioActual instanceof Administrador admin) admin.reporteAsistencia(salida); 
            	else salida.println("Reporte disponible solo para el administrador."); break;
            case "4": 
            	if (usuarioActual instanceof Administrador admin) admin.reporteRankings(salida); 
            	else club.getRankings().forEach(r -> salida.println(r.getJugador().getLogin()+" | "+r.getDisciplina().getNombre()+" | ELO="+r.getPuntaje())); break;
            case "5": club.getInventarioInstalaciones().getHistorial().getReservas().forEach(salida::println); break;
            case "6": club.getEntrenamientos().forEach(salida::println); break;
            case "7": 
            	if (usuarioActual instanceof Administrador admin) admin.reporteVentas(salida); 
            	else salida.println("Reporte disponible solo para el administrador."); break;
            case "0": return;
            default: salida.println("Opción no válida.");
        }
    }


}
