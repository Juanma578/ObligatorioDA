package ort.edu.uy.obligatorioDA.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CaballoParticipanteDto {
    private int numero;
    private String nombre;
    private double dividendoActual;
}
