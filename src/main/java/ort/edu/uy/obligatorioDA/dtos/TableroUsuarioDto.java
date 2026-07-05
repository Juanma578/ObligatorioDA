package ort.edu.uy.obligatorioDA.dtos;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TableroUsuarioDto {
    private String nombreJugador;
    private String iniciales;
    private double saldoActual;
    private double totalApostado;
    private double totalGanado;
    private List<CarreraUsuarioDto> carrerasDisponibles = new ArrayList<>();
    private List<ApuestaDto> misApuestas = new ArrayList<>();
}
