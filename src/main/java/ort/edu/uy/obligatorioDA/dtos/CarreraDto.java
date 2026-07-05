package ort.edu.uy.obligatorioDA.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ort.edu.uy.obligatorioDA.dominio.EstadosCarrera;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarreraDto {
    private int numero;
    private LocalDate fecha;
    private LocalTime horaFin;
    private EstadosCarrera estado;
    private int cantidadCaballos;
    private double totalApostado;
    private int cantidadApuestas;
}
