package ort.edu.uy.obligatorioDA.servicios.fachada;

import java.time.LocalDate;
import java.util.Collection;

import ort.edu.uy.obligatorioDA.dominio.Administrador;
import ort.edu.uy.obligatorioDA.dominio.Jornada;
import ort.edu.uy.obligatorioDA.dominio.Jugador;
import ort.edu.uy.obligatorioDA.dominio.SesionActiva;
import ort.edu.uy.obligatorioDA.dominio.Usuario;
import ort.edu.uy.obligatorioDA.dtos.CarreraDto;
import ort.edu.uy.obligatorioDA.dtos.ConfirmarApuestaDto;
import ort.edu.uy.obligatorioDA.dtos.GestionarCarreraDto;
import ort.edu.uy.obligatorioDA.dtos.TableroAdministradorDto;
import ort.edu.uy.obligatorioDA.dtos.TableroUsuarioDto;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.servicios.ServicioApuesta;

import ort.edu.uy.obligatorioDA.servicios.ServicioUsuario;
import ort.edu.uy.obligatorioDA.utils.Observador;

public class FachadaServicios {

    private static FachadaServicios instancia;

    private ServicioUsuario sUsuarios;
    private ServicioApuesta sApuesta;
    

    private FachadaServicios() {
        sUsuarios = new ServicioUsuario();
        sApuesta = new ServicioApuesta();
        
    }

    public static FachadaServicios getInstancia() {
        if (instancia == null) {
            instancia = new FachadaServicios();
        }
        return instancia;
    }

    public Administrador loginAdministrador(String nombreUsuario, String contrasenia) throws ApuestaException {
        return sUsuarios.loginAdministrador(nombreUsuario, contrasenia);
    }

    public Jugador loginJugador(String nombreUsuario, String contrasenia) throws ApuestaException {
        return sUsuarios.loginJugador(nombreUsuario, contrasenia);
    }

    public void logout(Usuario usuario) {
        sUsuarios.logout(usuario);
    }

    public Collection<SesionActiva> getSesionesActivas() {
        return sUsuarios.getSesiones();
    }

    public void agregar(Usuario usuario) {
        sUsuarios.agregar(usuario);                                                                                                                                     
    }

    public void agregarJornada(Jornada jornada) {
        sApuesta.agregarJornada(jornada);
    }

    public TableroAdministradorDto obtenerTableroAdministrador() throws ApuestaException {
        return sApuesta.obtenerTableroAdministrador();
    }

    public TableroAdministradorDto obtenerTableroAdministrador(LocalDate fecha) throws ApuestaException {
        return sApuesta.obtenerTableroAdministrador(fecha);
    }

    public CarreraDto obtenerCarreraParaGestion(int nroCarrera) throws ApuestaException {
        return sApuesta.obtenerCarreraParaGestion(nroCarrera);
    }

    public GestionarCarreraDto obtenerGestionCarrera(int nroCarrera) throws ApuestaException {
        return sApuesta.obtenerGestionCarrera(nroCarrera);
    }

    public GestionarCarreraDto abrirCarrera(int nroCarrera) throws ApuestaException {
        return sApuesta.abrirCarrera(nroCarrera);
    }

    public GestionarCarreraDto cerrarCarrera(int nroCarrera) throws ApuestaException {
        return sApuesta.cerrarCarrera(nroCarrera);
    }

    public GestionarCarreraDto finalizarCarrera(int nroCarrera, int nroCaballoGanador) throws ApuestaException {
        return sApuesta.finalizarCarrera(nroCarrera, nroCaballoGanador);
    }

    public TableroUsuarioDto obtenerTableroUsuario(Jugador jugador) throws ApuestaException {
        return sApuesta.obtenerTableroUsuario(jugador);
    }

    public ConfirmarApuestaDto prepararApuesta(Jugador jugador, int nroCarrera, int nroCaballo, double monto,
            String tipoApuesta) throws ApuestaException {
        return sApuesta.prepararApuesta(jugador, nroCarrera, nroCaballo, monto, tipoApuesta);
    }

    public void confirmarApuesta(Jugador jugador, ConfirmarApuestaDto apuestaEnCurso) throws ApuestaException {
        sApuesta.confirmarApuesta(jugador, apuestaEnCurso);
    }

    public void descartarApuesta(Jugador jugador, ConfirmarApuestaDto apuestaEnCurso) throws ApuestaException {
        sApuesta.descartarApuesta(jugador, apuestaEnCurso);
    }

    public void agregarObservadorApuestas(Observador observador) {
        sApuesta.agregarObservador(observador);
    }

    public void eliminarObservadorApuestas(Observador observador) {
        sApuesta.eliminarObservador(observador);
    }
}
