package clubDeportivoSeneca.gui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import clubDeportivoSeneca.modelo.deportes.DeporteIndividual;
import clubDeportivoSeneca.modelo.deportes.Padel;
import clubDeportivoSeneca.modelo.deportes.Tenis;
import clubDeportivoSeneca.modelo.deportes.TenisMesa;
import clubDeportivoSeneca.modelo.instalaciones.CanchaPadel;
import clubDeportivoSeneca.modelo.instalaciones.CanchaTenis;
import clubDeportivoSeneca.modelo.instalaciones.HorarioBloque;
import clubDeportivoSeneca.modelo.instalaciones.Instalacion;
import clubDeportivoSeneca.modelo.instalaciones.MesaTenisMesa;
import clubDeportivoSeneca.modelo.instalaciones.Modalidad;
import clubDeportivoSeneca.modelo.instalaciones.Reserva;
import clubDeportivoSeneca.modelo.inventario.Articulo;
import clubDeportivoSeneca.modelo.inventario.TipoSugerencia;
import clubDeportivoSeneca.modelo.turnos.SolicitudCambioTurno;
import clubDeportivoSeneca.modelo.turnos.Turno;
import clubDeportivoSeneca.modelo.usuario.Administrador;
import clubDeportivoSeneca.modelo.usuario.Comprador;
import clubDeportivoSeneca.modelo.usuario.Empleado;
import clubDeportivoSeneca.modelo.usuario.Jugador;
import clubDeportivoSeneca.modelo.usuario.Usuario;
import clubDeportivoSeneca.modelo.ventas.Alergeno;
import clubDeportivoSeneca.modelo.ventas.Bebida;
import clubDeportivoSeneca.modelo.ventas.Snack;
import clubDeportivoSeneca.modelo.ventas.Temperatura;
import clubDeportivoSeneca.modelo.ventas.VentaArticulosDeportivos;
import clubDeportivoSeneca.modelo.ventas.VentaCafeteria;
import clubDeportivoSeneca.persistencia.ArchivoPlano;
import clubDeportivoSeneca.sistema.ClubDeportivoSeneca;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
import javax.swing.*;
public abstract class PanelOperaciones extends PanelBase {
    private static final long serialVersionUID = 1L;
    private final JTextArea resultados = new JTextArea();
    protected PrintStream salida;
    protected PanelOperaciones(ClubDeportivoSeneca club, Usuario usuario, ArchivoPlano persistencia, String titulo, String... opciones) {
        super(club, usuario, persistencia);
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JPanel botones = new JPanel(new GridLayout(0,2,6,6));
        for (int i=0;i<opciones.length;i++) {
            String opcion = String.valueOf(i+1);
            JButton boton = new JButton(opciones[i]);
            boton.addActionListener(e -> ejecutarOperacion(opcion));
            botones.add(boton);
        }
        JPanel cabecera = new JPanel(new BorderLayout(5,5));
        cabecera.add(new JLabel(titulo), BorderLayout.NORTH);
        cabecera.add(botones, BorderLayout.CENTER);
        add(cabecera, BorderLayout.NORTH);
        resultados.setEditable(false); resultados.setLineWrap(true); resultados.setWrapStyleWord(true);
        add(new JScrollPane(resultados), BorderLayout.CENTER);
    }
    protected abstract void ejecutar(String opcion) throws Exception;
    private void ejecutarOperacion(String opcion) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(buffer,true,StandardCharsets.UTF_8)) {
            salida=out; ejecutar(opcion);
            if (buffer.size()==0) salida.println("No hay registros para mostrar.");
        } catch (Cancelado e) { resultados.setText("Operación cancelada."); return; }
        catch (Exception e) { mostrarError(e.getMessage()==null?e.toString():e.getMessage()); return; }
        finally { salida=null; }
        resultados.setText(buffer.toString(StandardCharsets.UTF_8)); resultados.setCaretPosition(0);
    }
    private static class Cancelado extends RuntimeException { private static final long serialVersionUID=1L; }
    protected void error(Exception e) { if(e instanceof Cancelado c) throw c; mostrarError(e.getMessage()); salida.println("No se pudo completar la operación: "+e.getMessage()); }
    protected String leer(String mensaje) {
        String valor=JOptionPane.showInputDialog(this,mensaje);
        if(valor==null) throw new Cancelado();
        if(valor.isBlank()) throw new IllegalArgumentException("El dato es obligatorio.");
        return valor.trim();
    }
    protected int entero(String mensaje) { return Integer.parseInt(leer(mensaje)); }
    protected LocalDate fecha(String mensaje) { return LocalDate.parse(leer(mensaje)); }
    protected LocalTime hora(String mensaje) { return LocalTime.parse(leer(mensaje)); }
    protected boolean siNo(String mensaje) {
        return elegir(mensaje,List.of("Sí","No"),Function.identity()).equals("Sí");
    }
    protected <T> T elegir(String mensaje,List<T> opciones,Function<T,String> etiqueta) {
        if(opciones.isEmpty()) throw new IllegalStateException("No hay registros disponibles.");
        JComboBox<String> combo=new JComboBox<>(opciones.stream().map(etiqueta).toArray(String[]::new));
        JPanel formulario=new JPanel(new BorderLayout(5,5)); formulario.add(new JLabel(mensaje),BorderLayout.NORTH); formulario.add(combo,BorderLayout.CENTER);
        if(JOptionPane.showConfirmDialog(this,formulario,"Seleccionar",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION) throw new Cancelado();
        return opciones.get(combo.getSelectedIndex());
    }
    protected String decision(String mensaje) { return elegir(mensaje,List.of("Aprobar","Rechazar"),Function.identity()); }
    protected void asignarTurno() throws Exception {
        exigirAdmin(); List<Empleado> empleados=club.getEmpleados();
        if(empleados.isEmpty()) throw new IllegalStateException("No hay empleados registrados.");
        JComboBox<String> empleado=new JComboBox<>(empleados.stream().map(e->e.getNombre()+" ("+e.getLogin()+")").toArray(String[]::new));
        JTextField fecha=new JTextField(LocalDate.now().toString()), inicio=new JTextField("08:00"), fin=new JTextField("12:00");
        JPanel formulario=new JPanel(new GridLayout(0,2,8,8));
        formulario.add(new JLabel("Empleado")); formulario.add(empleado); formulario.add(new JLabel("Fecha (AAAA-MM-DD)")); formulario.add(fecha);
        formulario.add(new JLabel("Hora inicio (HH:MM)")); formulario.add(inicio); formulario.add(new JLabel("Hora fin (HH:MM)")); formulario.add(fin);
        if(JOptionPane.showConfirmDialog(this,formulario,"Asignar turno",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION) throw new Cancelado();
        Turno turno=club.getGestorTurnos().asignarTurno(empleados.get(empleado.getSelectedIndex()),LocalDate.parse(fecha.getText().trim()),LocalTime.parse(inicio.getText().trim()),LocalTime.parse(fin.getText().trim()));
        guardarSilencioso(); salida.println("Turno asignado: "+turno.getFecha()+" | "+turno.getHoraInicio()+"-"+turno.getHoraFin());
    }
    protected String opcionAutorizada(String modulo, String opcion) {
        if ("0".equals(opcion) || usuarioActual instanceof Administrador) return opcion;
        if (usuarioActual == null) throw new SecurityException("Inicia sesión para acceder al menú.");
        String permitidas = switch (modulo) {
            case "MenuUsuarios" -> "1";
            case "MenuEquipos", "MenuPartidos", "MenuEntrenamientos" -> "1";
            case "MenuCompetencias" -> "1,7";
            case "MenuIndividuales" -> "1,2";
            case "MenuInstalaciones" -> usuarioActual instanceof Jugador ? "1,3,4" : "1,3";
            case "MenuTurnos" -> usuarioActual instanceof Empleado ? "1,3,4,5" : "";
            case "MenuInventario" -> usuarioActual instanceof Empleado ? "1,4,5" : "1";
            case "MenuVentas" -> "2,3";
            default -> "";
        };
        if (!java.util.Arrays.asList(permitidas.split(",")).contains(opcion))
            throw new SecurityException("La opción " + opcion + " requiere permisos adicionales.");
        return opcion;
    }
    protected void solicitarCambioTurno() throws Exception {
        Empleado empleado;
        if (usuarioActual instanceof Empleado e) empleado = e;
        else {
            List<Empleado> empleados = club.getEmpleados();
            if(empleados.isEmpty()) 
            	throw new IllegalStateException("No hay empleados registrados.");
            empleado = elegir("Empleado", empleados, Empleado::getLogin);
        }
        List<Turno> turnos = empleado.getTurnosSemanales();
        if(turnos.isEmpty()) 
        	throw new IllegalStateException("Este empleado no tiene turnos asignados.");
        Turno actual = elegir("Turno a cambiar",turnos,t -> t.getFecha()+" "+t.getHoraInicio()+"-"+t.getHoraFin());
        SolicitudCambioTurno solicitud = empleado.solicitarCambioTurno(actual, fecha("Nueva fecha (AAAA-MM-DD): "), hora("Nueva hora inicio (HH:MM): "), hora("Nueva hora fin (HH:MM): "));
        club.getGestorTurnos().registrarSolicitud(solicitud);
        salida.println("Solicitud creada y pendiente de aprobación.");
    }
    protected void crearInstalacion() throws Exception {
        String tipo = elegir("Tipo de instalación",List.of("Cancha de tenis","Cancha de pádel","Mesa de tenis de mesa"),Function.identity()); String id = leer("Identificador: "); DeporteIndividual d = elegirDisciplina(); Instalacion i;
        switch (tipo) {
            case "Cancha de tenis": i = new CanchaTenis(id, d); break;
            case "Cancha de pádel": i = new CanchaPadel(id, d); break;
            case "Mesa de tenis de mesa": i = new MesaTenisMesa(id, d, siNo("¿Techada?")); break;
            default: throw new IllegalArgumentException("Tipo de instalación no válido.");
        }
        club.registrarInstalacion(i); salida.println("Instalación registrada.");
    }
    protected void crearReserva() throws Exception {
        Jugador jugador = usuarioActual instanceof Jugador j ? j : elegirJugador(); Instalacion instalacion = elegirInstalacion(); LocalDate fecha = fecha("Fecha (AAAA-MM-DD): ");
        HorarioBloque horario = new HorarioBloque(hora("Hora inicio (HH:MM): "), hora("Hora fin (HH:MM): "));
        Modalidad modalidad = elegir("Modalidad",List.of(Modalidad.SENCILLOS,Modalidad.DOBLES),Enum::name);
        int cantidad = modalidad == Modalidad.SENCILLOS ? 2 : 4;
        Reserva reserva = club.crearReserva(jugador, instalacion, fecha, horario, cantidad, modalidad);
        salida.println("Reserva creada: " + reserva.getFecha() + " " + horario.getHoraInicio() + "-" + horario.getHoraFin());
    }
    protected void ventaTienda() throws Exception {
        Comprador comprador = elegirComprador(); VentaArticulosDeportivos venta = new VentaArticulosDeportivos(LocalDate.now(), comprador);
        boolean agregar = true;
        while (agregar) { Articulo a = elegirArticulo(); 
        int cantidad = entero("Cantidad: "); venta.agregarArticulo(a, cantidad, club.getInventarioArticulos()); agregar = siNo("¿Agregar otro artículo?"); }
        venta.finalizar(club.getInventarioArticulos()); club.registrarVenta(venta); guardarSilencioso(); salida.println("Venta finalizada. Total: $" + venta.getPrecioTotal());
    }
    protected void ventaCafeteria() throws Exception {
        Comprador comprador = elegirComprador(); VentaCafeteria venta = new VentaCafeteria(LocalDate.now(), comprador);
        boolean seguir = true;
        while (seguir) {
            String tipo = elegir("Producto",List.of("Bebida","Snack"),Function.identity());
            if (tipo.equals("Bebida")) { String nombre = leer("Nombre de bebida: "); int precio = entero("Precio: "); Temperatura t = elegir("Temperatura",List.of(Temperatura.FRIA,Temperatura.CALIENTE),Enum::name); venta.agregarBebida(new Bebida(nombre, precio, t), entero("Cantidad: ")); }
            else 
            	if (tipo.equals("Snack")) { Snack snack = new Snack(leer("Nombre del snack: "), entero("Precio: ")); if (siNo("¿Tiene alérgenos?")) snack.agregarAlergeno(new Alergeno(leer("Nombre del alérgeno: "))); venta.agregarSnack(snack, entero("Cantidad: ")); }
            else 
            	throw new IllegalArgumentException("Tipo de producto no válido.");
            seguir = siNo("¿Agregar otro producto?");
        }
        if (!venta.getAlergenosAInformar().isEmpty()) { if(!siNo("Alérgenos: "+venta.getAlergenosAInformar()+". ¿Se informó al comprador?")) throw new Cancelado(); }
        venta.confirmarAlergenos(); venta.finalizar(); club.registrarVenta(venta); guardarSilencioso(); salida.println("Venta finalizada. Total: $" + venta.getPrecioTotal());
    }
    protected void exigirAdmin() { 
    	if (!(usuarioActual instanceof Administrador)) 
    		throw new SecurityException("Esta operación requiere iniciar sesión como administrador."); }
    protected void guardarSilencioso() { 
    	try { persistencia.guardar(club); } 
    	catch(Exception e) { throw new IllegalStateException("No se pudieron guardar los datos: " + e.getMessage(), e); } }
    protected Comprador elegirComprador() {
        if(usuarioActual instanceof Comprador c) return c;
        List<Comprador> compradores=club.getUsuarios().values().stream().filter(u->u instanceof Comprador).map(u->(Comprador)u).toList();
        return elegir("Comprador",compradores,Comprador::getLogin);
    }
    protected Jugador elegirJugador() { return elegir("Jugador",club.consultarJugadoresActivos(),j->j.getLogin()+" | "+j.getNombre()); }
    protected Instalacion elegirInstalacion() { return elegir("Instalación",club.getInventarioInstalaciones().getInstalaciones(),i->i.getId()+" | "+i.getDisciplina().getNombre()); }
    protected Articulo elegirArticulo() {
        List<Articulo> articulos=new ArrayList<>(); club.getInventarioArticulos().getStock().values().forEach(m->m.keySet().forEach(a->{if(!articulos.contains(a)) articulos.add(a);}));
        return elegir("Artículo",articulos,a->a.getNombre()+" | $"+a.getPrecio());
    }
    protected DeporteIndividual elegirDisciplina() throws Exception {
        return switch(elegir("Disciplina",List.of("Tenis","Pádel","Tenis de mesa"),Function.identity())) {
            case "Tenis" -> new Tenis("Tenis",4); case "Pádel" -> new Padel("Pádel",3); default -> new TenisMesa("Tenis de mesa",6);
        };
    }
    protected TipoSugerencia elegirTipoSugerencia() { return elegir("Tipo de sugerencia",List.of(TipoSugerencia.ARTICULO,TipoSugerencia.SNACK),Enum::name); }
}