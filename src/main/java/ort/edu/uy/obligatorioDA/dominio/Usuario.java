package ort.edu.uy.obligatorioDA.dominio;

import lombok.Getter;

public abstract class Usuario {
    @Getter
    private String nombreUsuario;
    @Getter
    private String nombre;

    private String contrasenia;

    public boolean esContrasenaValida(String contrasenia) {
        return this.contrasenia.equals(contrasenia);
    }

    public Usuario(String nombreUsuario, String contrasenia, String nombreCompleto) {
        this.nombreUsuario = nombreUsuario;
        this.contrasenia = contrasenia;
        this.nombre = nombreCompleto;
    }

    public Boolean esSuNombre(String nombre) {
        return this.getNombre().equals(nombre);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
