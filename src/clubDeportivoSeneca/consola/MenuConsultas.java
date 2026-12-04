package clubDeportivoSeneca.consola;

import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class MenuConsultas extends ConsolaBase {
	public MenuConsultas(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia, LecturaConsola lectura) { super(club, usuario, persistencia, lectura); }
    public void ejecutar() {
        entrada.getSalida().println("\n--- CONSULTAS Y REPORTES ---\n1. Resumen general\n2. Reporte de resultados\n3. Reporte de asistencia\n4. Reporte de rankings\n5. Historial de reservas\n6. Historial de entrenamientos\n7. Reporte de ventas\n0. Volver");
        switch (leer("Opción: ")) {
            case "1":
                entrada.getSalida().println("Usuarios: " + club.getUsuarios().size() + " | jugadores activos: " + club.consultarJugadoresActivos().size());
                entrada.getSalida().println("Equipos: " + club.getEquipos().size() + " | competencias: " + club.getCircuitos().size());
                entrada.getSalida().println("Partidos internos: " + club.getPartidosInternos().size() + " | partidos de competencia: " + club.getPartidosCompetencia().size() + " | partidos individuales: " + club.getPartidosIndividuales().size());
                entrada.getSalida().println("Instalaciones: " + club.getInventarioInstalaciones().getInstalaciones().size() + " | reservas: " + club.getInventarioInstalaciones().getHistorial().getReservas().size());
                entrada.getSalida().println("Entrenamientos: " + club.getEntrenamientos().size() + " | turnos: " + club.getGestorTurnos().getTurnos().size() + " | ventas: " + club.getVentas().size()); break;
            case "2": 
            	if (usuarioActual instanceof Administrador admin) admin.reporteResultados(entrada.getSalida()); 
            	else entrada.getSalida().println("Reporte disponible solo para el administrador."); break;
            case "3": 
            	if (usuarioActual instanceof Administrador admin) admin.reporteAsistencia(entrada.getSalida()); 
            	else entrada.getSalida().println("Reporte disponible solo para el administrador."); break;
            case "4": 
            	if (usuarioActual instanceof Administrador admin) admin.reporteRankings(entrada.getSalida()); 
            	else club.getRankings().forEach(r -> entrada.getSalida().println(r.getJugador().getLogin()+" | "+r.getDisciplina().getNombre()+" | ELO="+r.getPuntaje())); break;
            case "5": club.getInventarioInstalaciones().getHistorial().getReservas().forEach(entrada.getSalida()::println); break;
            case "6": club.getEntrenamientos().forEach(entrada.getSalida()::println); break;
            case "7": 
            	if (usuarioActual instanceof Administrador admin) admin.reporteVentas(entrada.getSalida()); 
            	else entrada.getSalida().println("Reporte disponible solo para el administrador."); break;
            case "0": return;
            default: entrada.getSalida().println("Opción no válida.");
        }
    }


}
