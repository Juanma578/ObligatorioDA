package ort.edu.uy.obligatorioDA.dominio;

import lombok.Getter;

@Getter
public class SesionActiva {

    private Usuario usuario;

    public SesionActiva(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNombreUsuario() {
        return usuario.getNombreUsuario();
    }

    public String getNombre() {
        return usuario.getNombre();
    }

    public boolean esAdministrador() {
        return usuario instanceof Administrador;
    }

    public boolean esJugador() {
        return usuario instanceof Jugador;
    }
}