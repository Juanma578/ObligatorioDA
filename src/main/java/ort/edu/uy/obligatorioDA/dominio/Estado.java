package ort.edu.uy.obligatorioDA.dominio;

import ort.edu.uy.obligatorioDA.dtos.ConfirmarApuestaDto;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;

public interface Estado {
    String getNombre();

    Apuesta procesar(Jugador jugador, Carrera carrera, ConfirmarApuestaDto apuestaEnCurso) throws ApuestaException;

    boolean debeRegistrarApuesta();
}
