package clubDeportivoSeneca.servicio.estadisticas;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import clubDeportivoSeneca.integracion.Escenario;
import clubDeportivoSeneca.modelo.competencias.PartidoCompetencia;
import clubDeportivoSeneca.modelo.competencias.RequisitosInscripcionCircuito;
import clubDeportivoSeneca.modelo.competencias.TorneoCerros;
import clubDeportivoSeneca.modelo.deportes.Baloncesto;
import clubDeportivoSeneca.modelo.entrenamiento.Entrenamiento;
import clubDeportivoSeneca.modelo.entrenamiento.EstadoAsistencia;
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.partidos.EstadFutbol;
import clubDeportivoSeneca.modelo.partidos.PartidoInterno;
import clubDeportivoSeneca.modelo.usuario.Entrenador;
import clubDeportivoSeneca.modelo.usuario.Jugador;

public class EstadisticasEquiposTest {

    private Escenario e;
    private EstadisticasEquipos servicio;
    private Equipo a;
    private Equipo b;

    @BeforeEach
    public void setUp() throws Exception {
        e = new Escenario();
        servicio = new EstadisticasEquipos(e.club);
        a = e.equipo("Seneca A", e.sub15, 14, 7);
        b = e.equipo("Seneca B", e.sub15, 14, 7);
    }

    /** Juega y finaliza un partido interno con el marcador indicado. */
    private PartidoInterno jugar(Equipo local, Equipo visitante, int gl, int gv) throws Exception {
        PartidoInterno p = new PartidoInterno(LocalDate.now(), e.futbol, local, visitante);
        e.club.registrarPartidoInterno(p);
        p.registrarMarcador(gl, gv);
        p.finalizarPartido();
        return p;
    }

    private void jugarCerros(int gl, int gv) throws Exception {
        TorneoCerros cerros = new TorneoCerros("Cerros", "Liga", "2026-2", e.futbol, e.sub15,
                new RequisitosInscripcionCircuito(7, e.sub15));
        e.club.registrarCircuito(cerros);
        e.club.inscribirEquipoEnCompetencia(cerros, a, new ArrayList<Jugador>(a.getJugadores()));
        PartidoCompetencia p = new PartidoCompetencia(LocalDate.now(), a, "Colegio Andino", "Cancha 1", cerros);
        e.club.registrarPartidoCompetencia(p);
        p.registrarMarcador(gl, gv);
        p.finalizarPartido();
    }

    @Test
    @DisplayName("Pastel: cuenta victorias, empates y derrotas desde el punto de vista del equipo")
    public void resultadosDelEquipo() throws Exception {
        jugar(a, b, 2, 1);   // a gana de local
        jugar(b, a, 1, 1);   // empate
        jugar(b, a, 3, 0);   // a pierde de visitante
        jugarCerros(0, 2);   // a pierde en competencia

        Map<String, Double> todos = servicio.resultados(a, EstadisticasEquipos.TODOS);

        assertEquals(1.0, todos.get(EstadisticasEquipos.VICTORIAS), 0.001);
        assertEquals(1.0, todos.get(EstadisticasEquipos.EMPATES), 0.001);
        assertEquals(2.0, todos.get(EstadisticasEquipos.DERROTAS), 0.001);
        Map<String, Double> deB = servicio.resultados(b, EstadisticasEquipos.TODOS);
        assertEquals(1.0, deB.get(EstadisticasEquipos.VICTORIAS), 0.001, "Lo que a perdio de visitante lo gano b");
    }

    @Test
    @DisplayName("El filtro de tipo de competencia separa internos, ASCUN y Torneo de los Cerros")
    public void filtroPorTipoDeCompetencia() throws Exception {
        jugar(a, b, 2, 1);
        jugarCerros(0, 2);

        assertEquals(1.0, servicio.resultados(a, EstadisticasEquipos.INTERNOS).get(EstadisticasEquipos.VICTORIAS), 0.001);
        assertEquals(0.0, servicio.resultados(a, EstadisticasEquipos.INTERNOS).get(EstadisticasEquipos.DERROTAS), 0.001);
        assertEquals(1.0, servicio.resultados(a, EstadisticasEquipos.CERROS).get(EstadisticasEquipos.DERROTAS), 0.001);
        assertEquals(0, servicio.partidosDe(a, EstadisticasEquipos.ASCUN).size());
    }

    @Test
    @DisplayName("Los partidos que no se han finalizado no cuentan")
    public void partidosSinFinalizarNoCuentan() throws Exception {
        PartidoInterno pendiente = new PartidoInterno(LocalDate.now(), e.futbol, a, b);
        e.club.registrarPartidoInterno(pendiente);

        Map<String, Double> datos = servicio.resultados(a, EstadisticasEquipos.TODOS);

        assertEquals(0.0, datos.get(EstadisticasEquipos.VICTORIAS) + datos.get(EstadisticasEquipos.EMPATES)
                + datos.get(EstadisticasEquipos.DERROTAS), 0.001);
    }

    @Test
    @DisplayName("Barras: suma la estadistica de cada jugador en todos los partidos y deja en 0 a quien no tiene")
    public void golesPorJugador() throws Exception {
        Jugador goleador = a.getJugadores().get(0);
        PartidoInterno p1 = new PartidoInterno(LocalDate.now(), e.futbol, a, b);
        e.club.registrarPartidoInterno(p1);
        EstadFutbol s1 = new EstadFutbol(goleador, p1);
        s1.registrarGol();
        s1.registrarGol();
        p1.registrarEstadistica(s1);
        p1.registrarMarcador(2, 0);
        p1.finalizarPartido();
        PartidoInterno p2 = new PartidoInterno(LocalDate.now(), e.futbol, b, a);
        e.club.registrarPartidoInterno(p2);
        EstadFutbol s2 = new EstadFutbol(goleador, p2);
        s2.registrarGol();
        p2.registrarEstadistica(s2);
        p2.registrarMarcador(0, 1);
        p2.finalizarPartido();

        Map<String, Double> goles = servicio.estadisticaPorJugador(a, "Goles", EstadisticasEquipos.TODOS);

        assertEquals(7, goles.size(), "Aparecen todos los jugadores del equipo");
        assertEquals(3.0, goles.get(goleador.getNombre()), 0.001);
        assertEquals(0.0, goles.get(a.getJugadores().get(1).getNombre()), 0.001);
    }

    @Test
    @DisplayName("Las estadisticas disponibles dependen del deporte")
    public void estadisticasSegunDeporte() throws Exception {
        assertArrayEquals(new String[] { "Goles", "Asistencias", "Tarjetas amarillas" },
                EstadisticasEquipos.estadisticasDisponibles(e.futbol));
        assertArrayEquals(new String[] { "Puntos", "Rebotes" },
                EstadisticasEquipos.estadisticasDisponibles(new Baloncesto("Baloncesto", 5, false)));
    }

    @Test
    @DisplayName("Lineas: porcentaje de asistencia del equipo agrupado por semana")
    public void asistenciaPorSemana() throws Exception {
        Entrenador carlos = e.entrenador("carlos");
        LocalDate lunes = LocalDate.of(2026, 11, 2);
        List<Jugador> js = a.getJugadores();
        // Semana 1: dos sesiones. En la primera asisten los 7; en la segunda 3 asisten y 4 faltan.
        Entrenamiento s1 = e.club.planearEntrenamiento(carlos, lunes, LocalTime.of(16, 0), 60, e.cancha);
        s1.convocarEquipo(a);
        for (Jugador j : js) carlos.registrarAsistencia(s1, j, EstadoAsistencia.ASISTIO);
        Entrenamiento s2 = e.club.planearEntrenamiento(carlos, lunes.plusDays(2), LocalTime.of(16, 0), 60, e.cancha);
        s2.convocarEquipo(a);
        for (int i = 0; i < 7; i++) carlos.registrarAsistencia(s2, js.get(i), i < 3 ? EstadoAsistencia.ASISTIO : EstadoAsistencia.FALTO);
        // Semana 2: llegan tarde todos (cuenta como presente)
        Entrenamiento s3 = e.club.planearEntrenamiento(carlos, lunes.plusDays(7), LocalTime.of(16, 0), 60, e.cancha);
        s3.convocarEquipo(a);
        for (Jugador j : js) carlos.registrarAsistencia(s3, j, EstadoAsistencia.LLEGO_TARDE);

        Map<String, Double> datos = servicio.asistenciaPorSemana(a);

        assertEquals(2, datos.size());
        assertEquals(10 * 100.0 / 14, datos.get("Sem 02/11"), 0.01);
        assertEquals(100.0, datos.get("Sem 09/11"), 0.01);
        assertTrue(servicio.asistenciaPorSemana(b).isEmpty(), "b no tiene entrenamientos");
    }
}