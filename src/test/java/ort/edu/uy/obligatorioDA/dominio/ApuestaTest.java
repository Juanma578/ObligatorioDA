package ort.edu.uy.obligatorioDA.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import ort.edu.uy.obligatorioDA.utils.Observable;
import ort.edu.uy.obligatorioDA.utils.Observador;

class ApuestaTest {

    @Test
    void cambiarEstadoNotificaLaApuesta() {
        Apuesta apuesta = new Apuesta(100, 3, new Jugador("jugador", "1234", "Jugador Demo", 1000));
        ObservadorDePrueba observador = new ObservadorDePrueba();
        apuesta.agregarObservador(observador);

        apuesta.cambiarADescartada();

        assertSame(apuesta, observador.origen);
        assertSame(apuesta, observador.evento);
        assertEquals("Descartada", apuesta.obtenerEstado());
    }

    private static class ObservadorDePrueba implements Observador {
        private Observable origen;
        private Object evento;

        @Override
        public void actualizar(Observable origen, Object evento) {
            this.origen = origen;
            this.evento = evento;
        }
    }
}
