package clubDeportivoSeneca.gui.graficas;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import clubDeportivoSeneca.gui.PanelBase;
import clubDeportivoSeneca.modelo.competencias.PartidoCompetencia;
import clubDeportivoSeneca.modelo.equipos.Equipo;
import clubDeportivoSeneca.modelo.partidos.PartidoInterno;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

public class PanelGraficaEjemplo extends PanelBase implements ActionListener {

	private static final long serialVersionUID = 1L;
	private JComboBox<String> comboTipo;
	private JComboBox<Equipo> comboEquipo;
	private JButton botonMostrar;
	private JPanel centro;

	public PanelGraficaEjemplo(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
		super(club, usuario, persistencia);
		setLayout(new BorderLayout());

		// filtro y botón
		JPanel arriba = new JPanel();
		comboEquipo = new JComboBox<Equipo>();
		cargarEquipos();
		comboTipo = new JComboBox<String>();
		comboTipo.addItem("Pastel");
		comboTipo.addItem("Barras");
		comboTipo.addItem("Líneas");
		botonMostrar = new JButton("Mostrar");
		botonMostrar.addActionListener(this);
		arriba.add(new JLabel("Equipo:"));
		arriba.add(comboEquipo);
		arriba.add(new JLabel("Tipo de gráfica:"));
		arriba.add(comboTipo);
		arriba.add(botonMostrar);
		add(arriba, BorderLayout.NORTH);

		// gráfica
		centro = new JPanel(new BorderLayout());
		add(centro, BorderLayout.CENTER);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == botonMostrar) {
			Map<String, Double> datos = crearDatos();
			String tipo = (String) comboTipo.getSelectedItem();

			JPanel grafica;

			if (tipo.equals("Barras")) {
				GraficaBarras barras = new GraficaBarras();
				barras.setDatos("Resultados", "Partidos", datos);
				grafica = barras;

			} else if (tipo.equals("Líneas")) {
				GraficaLineas lineas = new GraficaLineas();
				lineas.setDatos("Resultados", "Partidos", datos);
				grafica = lineas;

			} else {
				GraficaPastel pastel = new GraficaPastel();
				pastel.setDatos("Resultados", datos);
				grafica = pastel;
			}

			centro.removeAll();
			centro.add(grafica, BorderLayout.CENTER);
			centro.revalidate();
			centro.repaint();
		}
	}

	// para que aparezcan los equipos nuevos
	@Override
	public void refrescar() {
		cargarEquipos();
	}

	private void cargarEquipos() {
		comboEquipo.removeAllItems();
		for (Equipo e : club.consultarEquiposActivos(null, null)) {
			comboEquipo.addItem(e);
		}
	}

	// si no hay equipos retorna "Sin datos"
	private Map<String, Double> crearDatos() {
	    Map<String, Double> datos = new LinkedHashMap<String, Double>();
	    Equipo equipo = (Equipo) comboEquipo.getSelectedItem();
	    if (equipo == null) {
	        return datos; 
	    }

	    int victorias = 0;
	    int derrotas = 0;
	    int empates = 0;

	    // partidos internos
	    for (PartidoInterno p : club.getPartidosInternos()) {
	        if (!p.isMarcadorRegistrado()) {
	            continue;
	        }
	        int propio;
	        int rival;
	        if (p.getEquipoLocal().equals(equipo)) {
	            propio = p.getMarcadorLocal();
	            rival = p.getMarcadorVisitante();
	        } else if (p.getEquipoVisitante().equals(equipo)) {
	            propio = p.getMarcadorVisitante();
	            rival = p.getMarcadorLocal();
	        } else {
	            continue;
	        }
	        if (propio > rival) {
	            victorias++;
	        } else if (propio < rival) {
	            derrotas++;
	        } else {
	            empates++;
	        }
	    }

	    // partidos de competencia
	    for (PartidoCompetencia p : club.getPartidosCompetencia()) {
	        if (p.isMarcadorRegistrado() && p.getEquipoLocal().equals(equipo)) {
	            if (p.getMarcadorLocal() > p.getMarcadorVisitante()) {
	                victorias++;
	            } else if (p.getMarcadorLocal() < p.getMarcadorVisitante()) {
	                derrotas++;
	            } else {
	                empates++;
	            }
	        }
	    }

	    datos.put("Victorias", (double) victorias);
	    datos.put("Derrotas", (double) derrotas);
	    datos.put("Empates", (double) empates);
	    return datos;
	}
}
