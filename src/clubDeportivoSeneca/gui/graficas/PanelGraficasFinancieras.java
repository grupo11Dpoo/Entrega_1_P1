package clubDeportivoSeneca.gui.graficas;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import clubDeportivoSeneca.gui.PanelBase;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.modelo.ventas.Rubro;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;
import clubDeportivoSeneca.servicio.estadisticas.EstadisticasFinancieras;

public class PanelGraficasFinancieras extends PanelBase {
	private static final long serialVersionUID = 1L;
    private final JTextField fecha = new JTextField(LocalDate.now().minusDays(4).toString(),10);
    private final JComboBox<String> rubro = new JComboBox<>(new String[]{"Todos","TIENDA","CAFETERIA","MENSUALIDADES"});
    private final GraficaBarras barras = new GraficaBarras();
    private final GraficaLineas lineas = new GraficaLineas();
    private final EstadisticasFinancieras servicio;
    public PanelGraficasFinancieras(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        super(club,usuario,persistencia); servicio=new EstadisticasFinancieras(club);
        setLayout(new BorderLayout()); JPanel filtros = new JPanel();
        filtros.add(new JLabel("Inicio (5 días):")); filtros.add(fecha); filtros.add(rubro);
        JButton actualizar = new JButton("Mostrar"); filtros.add(actualizar); actualizar.addActionListener(e -> refrescar());
        add(filtros,BorderLayout.NORTH); JTabbedPane graficas=new JTabbedPane();
        graficas.addTab("Ingresos por rubro",barras); graficas.addTab("Evolución diaria",lineas); add(graficas,BorderLayout.CENTER);
        add(new JLabel("Ingresos sin impuestos ni propinas. Mensualidades: sin registros si el modelo no los genera."),BorderLayout.SOUTH);
        refrescar();
    }
    @Override public void refrescar(){
        try { LocalDate inicio=LocalDate.parse(fecha.getText().trim()); Rubro r=rubro.getSelectedIndex()==0?null:Rubro.valueOf((String)rubro.getSelectedItem());
            barras.setDatos("Ingresos por rubro","COP",servicio.porRubro(inicio,r));
            lineas.setDatos("Ingresos por día","COP",servicio.porDia(inicio,r));
        } catch(RuntimeException e){mostrarError("Fecha o filtro inválido: "+e.getMessage());}
    }

}
