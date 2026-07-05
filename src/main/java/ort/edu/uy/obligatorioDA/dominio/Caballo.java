package ort.edu.uy.obligatorioDA.dominio;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Caballo {
    private String nombre;
    public Caballo(String nombre) {
        this.nombre = nombre;
    }
}
