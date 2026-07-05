package ort.edu.uy.obligatorioDA.dtos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarreraUsuarioDto {
    private int numero;
    private String nombre;
    private LocalDate fecha;
    private List<CaballoParticipanteDto> caballos = new ArrayList<>();
}
