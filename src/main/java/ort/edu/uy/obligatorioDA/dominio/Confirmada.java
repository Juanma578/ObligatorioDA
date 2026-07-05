package ort.edu.uy.obligatorioDA.dominio;

import ort.edu.uy.obligatorioDA.dtos.ConfirmarApuestaDto;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;

public class Confirmada extends EstadoApuesta {

    public Confirmada() {
        super("Confirmada", true);
    }

    @Override
    public Apuesta procesar(Jugador jugador, Carrera carrera, ConfirmarApuestaDto apuestaEnCurso)
            throws ApuestaException {
        jugador.debitarSaldo(apuestaEnCurso.getMontoDebitar());

        return new Apuesta(
                apuestaEnCurso.getMontoApostado(),
                apuestaEnCurso.getNumeroCaballo(),
                jugador,
                carrera,
                apuestaEnCurso.getTipoApuesta());
    }

}
