package ort.edu.uy.obligatorioDA.dtos;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ort.edu.uy.obligatorioDA.dominio.Administrador;
import ort.edu.uy.obligatorioDA.dominio.Jugador;
import ort.edu.uy.obligatorioDA.dominio.SesionActiva;
import ort.edu.uy.obligatorioDA.dominio.Usuario;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SesionActivaDto {

    private String nombreUsuario;
    private String nombre;
    private String tipoUsuario;

    public SesionActivaDto(SesionActiva sesionActiva) {
        Usuario usuario = sesionActiva.getUsuario();

        this.nombreUsuario = usuario.getNombreUsuario();
        this.nombre = usuario.getNombre();
        this.tipoUsuario = obtenerTipoUsuario(usuario);
    }

    private String obtenerTipoUsuario(Usuario usuario) {
        if (usuario instanceof Administrador) {
            return "Administrador";
        }

        if (usuario instanceof Jugador) {
            return "Jugador";
        }

        return "Usuario";
    }

    public static List<SesionActivaDto> listaDtos(Collection<SesionActiva> sesionesActivas) {
        List<SesionActivaDto> lista = new ArrayList<>();

        for (SesionActiva sesionActiva : sesionesActivas) {
            SesionActivaDto dto = new SesionActivaDto(sesionActiva);
            lista.add(dto);
        }

        return lista;
    }
}