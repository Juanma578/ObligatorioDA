package ort.edu.uy.obligatorioDA.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmarApuestaDto {
    private int numeroCarrera;
    private String nombreCarrera;
    private int numeroCaballo;
    private String nombreCaballo;
    private String tipoApuesta;
    private double dividendoActual;
    private double montoApostado;
    private double montoDebitar;
    private double montoPotencial;
}
