package clubDeportivoSeneca.servicio.estadisticas;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import clubDeportivoSeneca.modelo.competencias.Ascun;
import clubDeportivoSeneca.modelo.competencias.PartidoCompetencia;
import clubDeportivoSeneca.modelo.competencias.TorneoCerros;
import clubDeportivoSeneca.modelo.deportes.Baloncesto;
import clubDeportivoSeneca.modelo.deportes.DeporteDeConjunto;
import clubDeportivoSeneca.modelo.deportes.Futbol;
import clubDeportivoSeneca.modelo.entrenamiento.Asistencia;
import clubDeportivoSeneca.modelo.entrenamiento.Entrenamiento;
import clubDeportivoSeneca.modelo.entrenamiento.EstadoAsistencia;
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.partidos.EstadBaloncesto;
import clubDeportivoSeneca.modelo.partidos.EstadFutbol;
import clubDeportivoSeneca.modelo.partidos.EstadVoleibol;
import clubDeportivoSeneca.modelo.partidos.EstadisticaJugadorPartido;
import clubDeportivoSeneca.modelo.partidos.PartidoConjuntos;
import clubDeportivoSeneca.modelo.partidos.PartidoInterno;
import clubDeportivoSeneca.modelo.partidos.ResultadoPartido;
import clubDeportivoSeneca.modelo.usuario.Jugador;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;


public class EstadisticasEquipos {

    // Filtro "tipo de competencia"
    public static final String TODOS = "Todos";
    public static final String INTERNOS = "Partidos internos";
    public static final String ASCUN = "ASCUN";
    public static final String CERROS = "Torneo de los Cerros";

    public static final String VICTORIAS = "Victorias";
    public static final String EMPATES = "Empates";
    public static final String DERROTAS = "Derrotas";

    private static final DateTimeFormatter FORMATO_SEMANA = DateTimeFormatter.ofPattern("dd/MM");

    private ClubDeportivoSeneca club;

    public EstadisticasEquipos(ClubDeportivoSeneca club) {
        this.club = club;
    }

    /** Opciones del filtro de tipo de competencia. */
    public static String[] tiposCompetencia() {
        return new String[] { TODOS, INTERNOS, ASCUN, CERROS };
    }

    /** Estadisticas que se pueden comparar segun el deporte del equipo. */
    public static String[] estadisticasDisponibles(DeporteDeConjunto deporte) {
        if (deporte instanceof Futbol) {
            return new String[] { "Goles", "Asistencias", "Tarjetas amarillas" };
        }
        if (deporte instanceof Baloncesto) {
            return new String[] { "Puntos", "Rebotes" };
        }
        return new String[] { "Aces", "Bloqueos" };
    }

    /** Partidos finalizados en los que juega el equipo, segun el tipo de competencia. */
    public List<PartidoConjuntos> partidosDe(Equipo equipo, String tipo) {
        List<PartidoConjuntos> partidos = new ArrayList<PartidoConjuntos>();
        if (TODOS.equals(tipo) || INTERNOS.equals(tipo)) {
            for (PartidoInterno p : club.getPartidosInternos()) {
                if (p.isFinalizado() && (p.getEquipoLocal() == equipo || p.getEquipoVisitante() == equipo)) {
                    partidos.add(p);
                }
            }
        }
        if (!INTERNOS.equals(tipo)) {
            for (PartidoCompetencia p : club.getPartidosCompetencia()) {
                if (p.isFinalizado() && p.getEquipoLocal() == equipo && esDelTipo(p, tipo)) {
                    partidos.add(p);
                }
            }
        }
        return partidos;
    }

    private boolean esDelTipo(PartidoCompetencia partido, String tipo) {
        if (TODOS.equals(tipo)) {
            return true;
        }
        if (ASCUN.equals(tipo)) {
            return partido.getCircuito() instanceof Ascun;
        }
        return CERROS.equals(tipo) && partido.getCircuito() instanceof TorneoCerros;
    }

    /** Grafica de pastel: victorias, empates y derrotas del equipo. */
    public Map<String, Double> resultados(Equipo equipo, String tipo) throws Exception {
        Map<String, Double> datos = new LinkedHashMap<String, Double>();
        datos.put(VICTORIAS, 0.0);
        datos.put(EMPATES, 0.0);
        datos.put(DERROTAS, 0.0);
        for (PartidoConjuntos p : partidosDe(equipo, tipo)) {
            ResultadoPartido r = p.getResultadoLocal();
            boolean esLocal = p.getEquipoLocal() == equipo;
            String clave;
            if (r == ResultadoPartido.EMPATE) {
                clave = EMPATES;
            } else if ((r == ResultadoPartido.VICTORIA_LOCAL) == esLocal) {
                clave = VICTORIAS;
            } else {
                clave = DERROTAS;
            }
            datos.put(clave, datos.get(clave) + 1);
        }
        return datos;
    }

    /** Grafica de barras: total de una estadistica por cada jugador del equipo. */
    public Map<String, Double> estadisticaPorJugador(Equipo equipo, String estadistica, String tipo) {
        Map<String, Double> datos = new LinkedHashMap<String, Double>();
        for (Jugador j : equipo.getJugadores()) {
            datos.put(j.getNombre(), 0.0);
        }
        for (PartidoConjuntos p : partidosDe(equipo, tipo)) {
            for (EstadisticaJugadorPartido e : p.getEstadisticas()) {
                String nombre = e.getJugador().getNombre();
                if (datos.containsKey(nombre)) {
                    datos.put(nombre, datos.get(nombre) + valor(e, estadistica));
                }
            }
        }
        return datos;
    }

    private double valor(EstadisticaJugadorPartido e, String estadistica) {
        if (e instanceof EstadFutbol f) {
            if (estadistica.equals("Goles")) return f.getGoles();
            if (estadistica.equals("Asistencias")) return f.getAsistencias();
            if (estadistica.equals("Tarjetas amarillas")) return f.getAmarillas();
        } else if (e instanceof EstadBaloncesto b) {
            if (estadistica.equals("Puntos")) return b.getPuntos();
            if (estadistica.equals("Rebotes")) return b.getRebotes();
        } else if (e instanceof EstadVoleibol v) {
            if (estadistica.equals("Aces")) return v.getAces();
            if (estadistica.equals("Bloqueos")) return v.getBloqueos();
        }
        return 0;
    }

    public Map<String, Double> asistenciaPorSemana(Equipo equipo) {
        Map<LocalDate, int[]> porSemana = new TreeMap<LocalDate, int[]>(); // {presentes, convocados}
        for (Entrenamiento ent : club.getEntrenamientos()) {
            if (ent.getEquipoConvocado() != equipo) {
                continue;
            }
            LocalDate lunes = ent.getFecha().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            int[] cuenta = porSemana.computeIfAbsent(lunes, k -> new int[2]);
            cuenta[1] += ent.getConvocados().size();
            for (Asistencia a : ent.getAsistencias()) {
                if (a.getEstado() != EstadoAsistencia.FALTO) {
                    cuenta[0]++;
                }
            }
        }
        Map<String, Double> datos = new LinkedHashMap<String, Double>();
        for (Map.Entry<LocalDate, int[]> semana : porSemana.entrySet()) {
            int[] c = semana.getValue();
            double porcentaje = c[1] == 0 ? 0 : c[0] * 100.0 / c[1];
            datos.put("Sem " + semana.getKey().format(FORMATO_SEMANA), porcentaje);
        }
        return datos;
    }
}