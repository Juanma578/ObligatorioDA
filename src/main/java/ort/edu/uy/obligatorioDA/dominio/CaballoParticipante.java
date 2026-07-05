package ort.edu.uy.obligatorioDA.dominio;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CaballoParticipante {
    private Caballo caballo;
    private int numeroSilleta;
    private Carrera carrera;
    private int posicion;
    private double dividendoActual;

    public CaballoParticipante(Caballo caballo, int numeroSilleta, Carrera carrera) {
        this.caballo = caballo;
        this.numeroSilleta = numeroSilleta;
        this.carrera = carrera;
        this.posicion = 0; // 0 significa sin resultado
        this.dividendoActual = 0;
    }

    public CaballoParticipante(Caballo caballo, int numeroSilleta, Carrera carrera, double dividendoActual) {
        this(caballo, numeroSilleta, carrera);
        this.dividendoActual = dividendoActual;
    }

    public boolean tieneDividendoValido() {
        return dividendoActual > 1;
    }

    public void invalidarDividendo() {
        this.dividendoActual = 0;
    }
}
