package ort.edu.uy.obligatorioDA.dominio;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Hipodromo {
    private double comision;
    public Hipodromo(double comision) {
        this.comision = comision;
    }
}
