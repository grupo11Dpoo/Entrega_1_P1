package clubDeportivoSeneca.persistencia;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import clubDeportivoSeneca.modelo.competencias.Ascun;
import clubDeportivoSeneca.modelo.competencias.Fase;
import clubDeportivoSeneca.modelo.competencias.PartidoCompetencia;
import clubDeportivoSeneca.modelo.competencias.RequisitosInscripcionCircuito;
import clubDeportivoSeneca.modelo.competencias.TipoFase;
import clubDeportivoSeneca.modelo.competencias.TorneoCerros;
import clubDeportivoSeneca.modelo.deportes.Baloncesto;
import clubDeportivoSeneca.modelo.deportes.CategoriaEdad;
import clubDeportivoSeneca.modelo.entrenamiento.Entrenamiento;
import clubDeportivoSeneca.modelo.entrenamiento.EstadoAsistencia;
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.instalaciones.Instalacion;
import clubDeportivoSeneca.modelo.partidos.EstadBaloncesto;
import clubDeportivoSeneca.modelo.partidos.EstadFutbol;
import clubDeportivoSeneca.modelo.partidos.PartidoConjuntos;
import clubDeportivoSeneca.modelo.partidos.PartidoInterno;
import clubDeportivoSeneca.modelo.usuario.Entrenador;
import clubDeportivoSeneca.modelo.usuario.Jugador;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;


public final class DatosPruebaEquipos {

    private DatosPruebaEquipos() {
    }

    public static void agregar(ClubDeportivoSeneca club, Equipo futbolA, Entrenador entrenador,
            Instalacion instalacion) throws Exception {

        CategoriaEdad mayores = futbolA.getCategoriaEdad();

        String[] nombresA = {"Mateo Ruiz", "Sara Torres", "Diego Castro", "Valentina Rojas", "Andrés Mora", "Camila Díaz"};
        String[] posicionesA = {"Portero", "Defensa", "Mediocampo", "Mediocampo", "Delantero", "Defensa"};
        for (int i = 0; i < nombresA.length; i++) {
            Jugador j = club.crearJugador("futa" + (i + 1), "1234", nombresA[i], LocalDate.of(1999 + i % 4, 1 + i, 10));
            club.inscribirJugadorEnEquipo(futbolA, j, posicionesA[i], 10 + i);
        }

        Equipo futbolB = club.crearEquipo("Séneca Fútbol B", futbolA.getDeporte(), mayores, 20);
        String[] nombresB = {"Tomás Vega", "Laura Pinto", "Felipe Ríos", "Daniela León", "Samuel Ortiz", "Lucía Navarro", "Pablo Herrera"};
        for (int i = 0; i < nombresB.length; i++) {
            Jugador j = club.crearJugador("futb" + (i + 1), "1234", nombresB[i], LocalDate.of(2000 + i % 3, 2 + i, 5));
            club.inscribirJugadorEnEquipo(futbolB, j, "Jugador", i + 1);
        }

        int[][] marcadores = {{3, 1}, {1, 1}, {0, 2}, {2, 1}, {4, 2}};
        for (int p = 0; p < marcadores.length; p++) {
            PartidoInterno partido = new PartidoInterno(LocalDate.of(2026, 9, 5).plusWeeks(p),
                    futbolA.getDeporte(), futbolA, futbolB);
            club.registrarPartidoInterno(partido);
            partido.registrarMarcador(marcadores[p][0], marcadores[p][1]);
            repartirGoles(partido, futbolA.getJugadores(), marcadores[p][0], p);
            repartirGoles(partido, futbolB.getJugadores(), marcadores[p][1], p);
            partido.finalizarPartido();
        }

        TorneoCerros cerros = new TorneoCerros("Torneo de los Cerros", "Liga de Bogotá", "2026",
                futbolA.getDeporte(), mayores, new RequisitosInscripcionCircuito(7, mayores));
        club.registrarCircuito(cerros);
        club.inscribirEquipoEnCompetencia(cerros, futbolA, futbolA.getJugadores());
        String[] rivales = {"Colegio Andino", "Club Los Pinos", "Deportivo Usaquén"};
        int[][] marcadoresCerros = {{2, 0}, {1, 3}, {2, 2}};
        for (int p = 0; p < rivales.length; p++) {
            PartidoCompetencia partido = new PartidoCompetencia(LocalDate.of(2026, 10, 10).plusWeeks(p),
                    futbolA, rivales[p], "Cancha Séneca", cerros);
            club.registrarPartidoCompetencia(partido);
            partido.registrarMarcador(marcadoresCerros[p][0], marcadoresCerros[p][1]);
            repartirGoles(partido, futbolA.getJugadores(), marcadoresCerros[p][0], p + 1);
            partido.finalizarPartido();
            cerros.registrarResultado(partido);
        }

        Equipo baloncesto = club.crearEquipo("Séneca Baloncesto", new Baloncesto("Baloncesto", 5, false), mayores, 12);
        List<Jugador> jugadoresA = futbolA.getJugadores();
        for (int i = 0; i < 6; i++) {
            club.inscribirJugadorEnEquipo(baloncesto, jugadoresA.get(i), "Jugador", 20 + i);
        }
        Ascun ascun = new Ascun("ASCUN Baloncesto", "ASCUN", "2026", baloncesto.getDeporte(), mayores,
                new RequisitosInscripcionCircuito(5, mayores));
        club.registrarCircuito(ascun);
        Fase grupos = ascun.crearFase(TipoFase.GRUPOS, "Fase de grupos");
        club.inscribirEquipoEnCompetencia(ascun, baloncesto, baloncesto.getJugadores());
        String[] rivalesAscun = {"U. Javeriana", "U. Nacional"};
        int[][] marcadoresAscun = {{68, 61}, {55, 70}};
        for (int p = 0; p < rivalesAscun.length; p++) {
            PartidoCompetencia partido = new PartidoCompetencia(LocalDate.of(2026, 10, 15).plusWeeks(p),
                    baloncesto, rivalesAscun[p], "Coliseo", ascun);
            grupos.agregarPartido(partido);
            club.registrarPartidoCompetencia(partido);
            partido.registrarMarcador(marcadoresAscun[p][0], marcadoresAscun[p][1]);
            List<Jugador> jb = baloncesto.getJugadores();
            for (int i = 0; i < jb.size(); i++) {
                EstadBaloncesto e = new EstadBaloncesto(jb.get(i), partido);
                e.registrarPuntos(4 + (i * 3 + p * 5) % 14);
                for (int r = 0; r < (i + p) % 5; r++) {
                    e.registrarRebote();
                }
                partido.registrarEstadistica(e);
            }
            partido.finalizarPartido();
        }

        planearEntrenamientos(club, entrenador, instalacion, futbolA, LocalDate.of(2026, 10, 5), 6, LocalTime.of(16, 0));
        planearEntrenamientos(club, entrenador, instalacion, futbolB, LocalDate.of(2026, 10, 7), 6, LocalTime.of(18, 0));
    }

    private static void repartirGoles(PartidoConjuntos partido, List<Jugador> jugadores, int goles, int semilla)
            throws Exception {
        List<EstadFutbol> estadisticas = new ArrayList<>();
        for (Jugador j : jugadores) {
            estadisticas.add(new EstadFutbol(j, partido));
        }
        for (int g = 0; g < goles; g++) {
            int quien = jugadores.size() - 1 - ((g + semilla) % 4);
            estadisticas.get(quien).registrarGol();
            estadisticas.get((quien + 2) % jugadores.size()).registrarAsistencia();
        }
        if (semilla % 2 == 0) {
            estadisticas.get(semilla % jugadores.size()).registrarAmarilla();
        }
        for (EstadFutbol e : estadisticas) {
            partido.registrarEstadistica(e);
        }
    }
    private static void planearEntrenamientos(ClubDeportivoSeneca club, Entrenador entrenador,
            Instalacion instalacion, Equipo equipo, LocalDate inicio, int semanas, LocalTime hora) throws Exception {
        for (int s = 0; s < semanas; s++) {
            Entrenamiento e = club.planearEntrenamiento(entrenador, inicio.plusWeeks(s), hora, 90, instalacion);
            e.convocarEquipo(equipo);
            List<Jugador> convocados = e.getConvocados();
            int[] faltasPorSemana = {1, 0, 3, 2, 4, 1};
            int faltas = faltasPorSemana[s % faltasPorSemana.length];
            for (int i = 0; i < convocados.size(); i++) {
                int turno = (i + s) % convocados.size();
                EstadoAsistencia estado;
                if (turno < faltas) {
                    estado = EstadoAsistencia.FALTO;
                } else if (turno == faltas) {
                    estado = EstadoAsistencia.LLEGO_TARDE;
                } else {
                    estado = EstadoAsistencia.ASISTIO;
                }
                e.registrarAsistencia(convocados.get(i), estado);
                if (estado != EstadoAsistencia.FALTO) {
                    e.registrarEvaluacion(convocados.get(i), 3 + (i + s) % 3, "Buen trabajo");
                }
            }
        }
    }
}