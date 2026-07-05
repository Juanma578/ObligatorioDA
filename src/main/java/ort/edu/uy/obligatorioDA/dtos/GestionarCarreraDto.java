package ort.edu.uy.obligatorioDA.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ort.edu.uy.obligatorioDA.dominio.EstadosCarrera;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GestionarCarreraDto {
    private int numero;
    private String nombre;
    private EstadosCarrera estado;
    private double totalApostado;
    private List<CaballoGestionDto> caballos;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CaballoGestionDto {
        private int numero;
        private String nombre;
        private double dividendoActual;
        private double totalApostado;
        private int cantidadApuestas;
    }
}
