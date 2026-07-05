package ort.edu.uy.obligatorioDA.servicios;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import ort.edu.uy.obligatorioDA.dominio.Administrador;
import ort.edu.uy.obligatorioDA.dominio.Jugador;
import ort.edu.uy.obligatorioDA.dominio.SesionActiva;
import ort.edu.uy.obligatorioDA.dominio.Usuario;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;

public class ServicioUsuario {

    private List<Usuario> usuarios;
    private List<SesionActiva> sesiones;

    public ServicioUsuario() {
        this.usuarios = new ArrayList<>();
        this.sesiones = new ArrayList<>();
    }

    public Administrador loginAdministrador(String nombreUsuario, String contrasenia) throws ApuestaException {

        Usuario usuario = buscarUsuario(nombreUsuario, contrasenia);

        if (!(usuario instanceof Administrador)) {
            throw new ApuestaException("Usuario no es administrador");
        }

        if (tieneSesionActiva(usuario)) {
            throw new ApuestaException("El administrador ya tiene una sesion activa");
        }

        registrarSesion(usuario);

        return (Administrador) usuario;
    }

    public Jugador loginJugador(String nombreUsuario, String contrasenia) throws ApuestaException {

        Usuario usuario = buscarUsuario(nombreUsuario, contrasenia);

        if (!(usuario instanceof Jugador)) {
            throw new ApuestaException("Usuario no es jugador");
        }

        registrarSesion(usuario);

        return (Jugador) usuario;
    }

    private Usuario buscarUsuario(String nombreUsuario, String contrasenia) throws ApuestaException {

        for (Usuario usuario : usuarios) {
            if (usuario.getNombreUsuario().equals(nombreUsuario)
                    && usuario.esContrasenaValida(contrasenia)) {
                return usuario;
            }
        }

        throw new ApuestaException("Usuario y/o contraseña incorrectos");
    }

    private void registrarSesion(Usuario usuario) {

        if (!tieneSesionActiva(usuario)) {
            SesionActiva sesion = new SesionActiva(usuario);
            sesiones.add(sesion);
        }
    }

    private boolean tieneSesionActiva(Usuario usuario) {

        for (SesionActiva sesion : sesiones) {
            if (sesion.getUsuario().equals(usuario)) {
                return true;
            }
        }

        return false;
    }

    public void logout(Usuario usuario) {

        SesionActiva sesionABorrar = null;

        for (SesionActiva sesion : sesiones) {
            if (sesion.getUsuario().equals(usuario)) {
                sesionABorrar = sesion;
            }
        }

        if (sesionABorrar != null) {
            sesiones.remove(sesionABorrar);
        }
    }

    public void agregar(Usuario usuario) {
        usuarios.add(usuario);
    }

    public Collection<SesionActiva> getSesiones() {
        return sesiones;
    }
}
