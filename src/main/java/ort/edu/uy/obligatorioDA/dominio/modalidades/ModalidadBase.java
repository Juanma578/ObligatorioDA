package ort.edu.uy.obligatorioDA.dominio.modalidades;

public abstract class ModalidadBase implements ModalidadApuesta {
    private String nombre;

    public ModalidadBase(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String getNombre() {
        return nombre;
    }
}
