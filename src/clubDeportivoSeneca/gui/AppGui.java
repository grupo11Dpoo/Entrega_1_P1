package clubDeportivoSeneca.gui;


import javax.swing.JOptionPane;

import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

// inicia la aplicacion. por ahora solo funciona con usuario: admin, contraseña: admin123
public class AppGui {

    public static void main(String[] args) {
        ArchivoPlano persistencia = args.length > 0 ? new ArchivoPlano(args[0]) : new ArchivoPlano();
        try {
            ClubDeportivoSeneca club = persistencia.cargar();
            if (club == null) {
                club = new ClubDeportivoSeneca();
                club.setAdministrador(new Administrador("admin", "admin123"));
                persistencia.guardar(club);
            }
            if (club.getAdministrador() != null) {
                club.getAdministrador().setClub(club);
            }
            VentanaLogin login = new VentanaLogin(club, persistencia);
            login.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al iniciar: " + e.getMessage());
        }
    }
}