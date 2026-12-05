package clubDeportivoSeneca.gui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import clubDeportivoSeneca.gui.graficas.PanelGraficas;
import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// ventana principal. hay una pestaña por modulo
public class VentanaPrincipal extends JFrame implements ActionListener, ChangeListener {

    private static final long serialVersionUID = 1L;
	private ClubDeportivoSeneca club;
    private Usuario usuarioActual;
    private ArchivoPlano persistencia;

    private JTabbedPane pestanas;
    private JButton botonGuardar;
    private JButton botonPassword;
    private JButton botonCerrarSesion;

    public VentanaPrincipal(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia) {
        this.club = club;
        this.usuarioActual = usuario;
        this.persistencia = persistencia;

        setTitle("Club Deportivo Séneca - " + usuario.getLogin());
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        pestanas = new JTabbedPane();
        pestanas.addTab("Usuarios", new PanelUsuarios(club, usuario, persistencia));
        pestanas.addTab("Equipos", new clubDeportivoSeneca.gui.equipos.PanelEquipos(club, usuario, persistencia));
        pestanas.addTab("Partidos", new clubDeportivoSeneca.gui.partidos.PanelPartidosInternos(club, usuario, persistencia));
        pestanas.addTab("Competencias", new clubDeportivoSeneca.gui.competencias.PanelCompetencias(club, usuario, persistencia));
        pestanas.addTab("Individuales", new PanelIndividuales(club, usuario, persistencia));
        pestanas.addTab("Instalaciones", new clubDeportivoSeneca.gui.instalaciones.PanelInstalaciones(club, usuario, persistencia));
        pestanas.addTab("Entrenamientos", new clubDeportivoSeneca.gui.entrenamientos.PanelEntrenamientos(club, usuario, persistencia));
        pestanas.addTab("Turnos", new clubDeportivoSeneca.gui.turnos.PanelTurnos(club, usuario, persistencia));
        pestanas.addTab("Inventario", new clubDeportivoSeneca.gui.inventario.PanelInventario(club, usuario, persistencia));
        pestanas.addTab("Ventas", new clubDeportivoSeneca.gui.ventas.PanelVentas(club, usuario, persistencia));
        pestanas.addTab("Consultas", new clubDeportivoSeneca.gui.consultas.PanelReportes(club, usuario, persistencia));
        
        if (usuario instanceof Administrador) {
        	pestanas.addTab("Gráficas", new PanelGraficas(club, usuario, persistencia));
            pestanas.addTab("Finanzas", new clubDeportivoSeneca.gui.graficas.PanelGraficasFinancieras(club, usuario, persistencia));
        }
       
        pestanas.addChangeListener(this);
        add(pestanas, BorderLayout.CENTER);

        // botones de abajo
        JPanel abajo = new JPanel();
        botonGuardar = new JButton("Guardar");
        botonPassword = new JButton("Cambiar contraseña");
        botonCerrarSesion = new JButton("Cerrar sesión");
        botonGuardar.addActionListener(this);
        botonPassword.addActionListener(this);
        botonCerrarSesion.addActionListener(this);
        abajo.add(botonGuardar);
        abajo.add(botonPassword);
        abajo.add(botonCerrarSesion);
        add(abajo, BorderLayout.SOUTH);
    }

    //
    @Override
    public void stateChanged(ChangeEvent e) {
        PanelBase panel = (PanelBase) pestanas.getSelectedComponent();
        panel.refrescar();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == botonGuardar) {
            guardar();
            JOptionPane.showMessageDialog(this, "Datos guardados.");
        } else if (e.getSource() == botonPassword) {
            cambiarPassword();
        } else if (e.getSource() == botonCerrarSesion) {
            guardar();
            dispose();
            new VentanaLogin(club, persistencia).setVisible(true);
        }
    }

    private void guardar() {
        try {
            persistencia.guardar(club);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage());
        }
    }

    private void cambiarPassword() {
        try {
            String actual = JOptionPane.showInputDialog(this, "Contraseña actual:");
            if (actual == null) return;
            String nueva = JOptionPane.showInputDialog(this, "Nueva contraseña:");
            if (nueva == null) return;
            usuarioActual.cambiarPassword(actual, nueva);
            guardar();
            JOptionPane.showMessageDialog(this, "Contraseña modificada.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
