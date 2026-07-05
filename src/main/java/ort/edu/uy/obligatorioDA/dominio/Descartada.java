package ort.edu.uy.obligatorioDA.dominio;

import ort.edu.uy.obligatorioDA.dtos.ConfirmarApuestaDto;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;

public class Descartada extends EstadoApuesta {

    public Descartada() {
        super("Descartada", false);
    }

    @Override
    public Apuesta procesar(Jugador jugador, Carrera carrera, ConfirmarApuestaDto apuestaEnCurso)
            throws ApuestaException {
        Apuesta apuesta = new Apuesta(
                apuestaEnCurso.getMontoApostado(),
                apuestaEnCurso.getNumeroCaballo(),
                jugador,
                carrera,
                apuestaEnCurso.getTipoApuesta());

        apuesta.cambiarADescartada();
        return apuesta;
    }

}
