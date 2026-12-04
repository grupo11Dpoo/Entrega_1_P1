package clubDeportivoSeneca.gui;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// inicio de sesion.
public class VentanaLogin extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
	private ClubDeportivoSeneca club;
    private ArchivoPlano persistencia;

    private JTextField campoUsuario;
    private JPasswordField campoPassword;
    private JButton botonIngresar;
    private JButton botonRegistrar;

    public VentanaLogin(ClubDeportivoSeneca club, ArchivoPlano persistencia) {
        this.club = club;
        this.persistencia = persistencia;

        setTitle("Club Deportivo Séneca");
        setSize(350, 180);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 5, 5));

        campoUsuario = new JTextField();
        campoPassword = new JPasswordField();
        botonIngresar = new JButton("Iniciar sesión");
        botonRegistrar = new JButton("Registrar jugador");
        botonIngresar.addActionListener(this);
        botonRegistrar.addActionListener(this);

        add(new JLabel("Usuario:"));
        add(campoUsuario);
        add(new JLabel("Contraseña:"));
        add(campoPassword);
        add(botonRegistrar);
        add(botonIngresar);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == botonIngresar) {
            iniciarSesion();
        } else if (e.getSource() == botonRegistrar) {
            registrarJugador();
        }
    }

    private void iniciarSesion() {
        String login = campoUsuario.getText();
        String password = new String(campoPassword.getPassword());
        Usuario usuario = club.iniciarSesion(login, password);
        if (usuario == null) {
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas.");
        } else {
            dispose();
            VentanaPrincipal principal = new VentanaPrincipal(club, usuario, persistencia);
            principal.setVisible(true);
        }
    }

    private void registrarJugador() {
        try {
            String nombre = JOptionPane.showInputDialog(this, "Nombre:");
            if (nombre == null) {
            	return;
            }
            String login = JOptionPane.showInputDialog(this, "Usuario:");
            if (login == null) {
            	return;
            }
            String password = JOptionPane.showInputDialog(this, "Contraseña:");
            if (password == null) {
            	return;
            }
            String fecha = JOptionPane.showInputDialog(this, "Nacimiento (AAAA-MM-DD):");
            if (fecha == null) {
            	return;
            }

            club.crearJugador(login, password, nombre, LocalDate.parse(fecha));
            persistencia.guardar(club);
            JOptionPane.showMessageDialog(this, "Registro exitoso. Ya puedes iniciar sesión.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
