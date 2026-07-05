package ort.edu.uy.obligatorioDA.dominio;

public abstract class EstadoApuesta implements Estado {
    private String nombre;
    private boolean registrarApuesta;

    public EstadoApuesta(String nombre, boolean registrarApuesta) {
        this.nombre = nombre;
        this.registrarApuesta = registrarApuesta;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public boolean debeRegistrarApuesta() {
        return registrarApuesta;
    }
}
