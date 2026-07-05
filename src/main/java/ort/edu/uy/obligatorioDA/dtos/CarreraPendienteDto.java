package ort.edu.uy.obligatorioDA.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ort.edu.uy.obligatorioDA.dominio.EstadosCarrera;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarreraPendienteDto {
    private int numero;
    private EstadosCarrera estado;
    private int cantidadCaballos;
    private double totalApostado;
    private int cantidadApuestas;
}
