package clubDeportivoSeneca.servicio.estadisticas;

import java.time.LocalDate;
import java.util.*;
import clubDeportivoSeneca.modelo.ventas.*;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class EstadisticasFinancieras {
    private final ClubDeportivoSeneca club;
    public EstadisticasFinancieras(ClubDeportivoSeneca club) { this.club = club; }
    public static double neto(VentaServiciosAdicionales v) {
        if (v instanceof VentaArticulosDeportivos tienda) return tienda.getPrecioTotal()-tienda.calcularIva();
        if (v instanceof VentaCafeteria cafe) return cafe.getPrecioTotal()-cafe.calcularImpuesto()-cafe.calcularPropina();
        return v.getPrecioTotal();
    }
    public Map<String,Double> porRubro(LocalDate inicio, Rubro filtro) {
        Map<String,Double> datos = new LinkedHashMap<>();
        for (Rubro r : Rubro.values()) if (filtro==null || filtro==r) datos.put(r.name(),0.0);
        for (VentaServiciosAdicionales v : club.getVentas())
            if (incluye(v,inicio,filtro)) datos.merge(v.getRubro().name(),neto(v),Double::sum);
        return datos;
    }
    public Map<String,Double> porDia(LocalDate inicio, Rubro filtro) {
        Map<String,Double> datos = new LinkedHashMap<>();
        for(int i=0;i<5;i++) datos.put(inicio.plusDays(i).toString(),0.0);
        for (VentaServiciosAdicionales v : club.getVentas())
            if (incluye(v,inicio,filtro)) datos.merge(v.getFecha().toString(),neto(v),Double::sum);
        return datos;
    }
    private boolean incluye(VentaServiciosAdicionales v, LocalDate inicio,Rubro filtro) {
        return v.isFinalizada() && !v.getFecha().isBefore(inicio) && v.getFecha().isBefore(inicio.plusDays(5)) && (filtro==null || v.getRubro()==filtro);
    }
}

