package ort.edu.uy.obligatorioDA.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import ort.edu.uy.obligatorioDA.dominio.Apuesta;
import ort.edu.uy.obligatorioDA.dominio.Caballo;
import ort.edu.uy.obligatorioDA.dominio.Carrera;
import ort.edu.uy.obligatorioDA.dominio.Jornada;
import ort.edu.uy.obligatorioDA.dominio.Jugador;
import ort.edu.uy.obligatorioDA.dtos.ConfirmarApuestaDto;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.utils.Observable;
import ort.edu.uy.obligatorioDA.utils.Observador;

class ServicioApuestaTest {

    @Test
    void confirmarApuestaNotificaLaApuestaCreada() throws ApuestaException {
        ServicioApuesta servicio = new ServicioApuesta();
        ObservadorDePrueba observador = new ObservadorDePrueba();
        servicio.agregarObservador(observador);

        Jornada jornada = new Jornada(LocalDate.now());
        Carrera carrera = new Carrera(1, LocalDate.now(), jornada);
        carrera.agregarParticipante(new Caballo("Relampago"), 7, 2.5);
        carrera.abrir();
        jornada.getCarreras().add(carrera);
        servicio.agregarJornada(jornada);

        Jugador jugador = new Jugador("jugador", "1234", "Jugador Demo", 1000);
        ConfirmarApuestaDto apuestaEnCurso = servicio.prepararApuesta(jugador, 1, 7, 200, "Simple");

        servicio.confirmarApuesta(jugador, apuestaEnCurso);

        assertSame(servicio, observador.origen);
        Apuesta apuesta = assertInstanceOf(Apuesta.class, observador.evento);
        assertSame(apuesta, carrera.getApuestas().get(0));
        assertSame(apuesta, jugador.getHistorialApuestas().get(0));
        assertEquals(200, apuesta.getMonto());
        assertEquals(7, apuesta.getNroRegistrodeCaballo());
    }

    @Test
    void prepararApuestaDevuelveCeroSiTodaviaNoHayDividendoValido() throws ApuestaException {
        ServicioApuesta servicio = new ServicioApuesta();
        Jornada jornada = new Jornada(LocalDate.now());
        Carrera carrera = new Carrera(9, LocalDate.now(), jornada);
        carrera.agregarParticipante(new Caballo("Rio Dulce"), 6, 12.30);
        carrera.abrir();
        jornada.getCarreras().add(carrera);
        servicio.agregarJornada(jornada);

        Jugador jugador = new Jugador("jugador", "1234", "Jugador Demo", 5000);

        ConfirmarApuestaDto apuestaEnCurso = servicio.prepararApuesta(jugador, 9, 6, 1500, "Simple");

        assertEquals(0, apuestaEnCurso.getDividendoActual());
        assertEquals(0, apuestaEnCurso.getMontoPotencial());
    }

    @Test
    void confirmarApuestaDejaDividendoEnCeroSiNoEsValido() throws ApuestaException {
        ServicioApuesta servicio = new ServicioApuesta();
        Jornada jornada = new Jornada(LocalDate.now());
        Carrera carrera = new Carrera(9, LocalDate.now(), jornada);
        carrera.agregarParticipante(new Caballo("Rio Dulce"), 6, 12.30);
        carrera.abrir();
        jornada.getCarreras().add(carrera);
        servicio.agregarJornada(jornada);

        confirmar(servicio, carrera, 6, 1500, "Simple");

        assertEquals(0, carrera.getParticipantes().get(0).getDividendoActual());
    }

    @Test
    void finalizarCarreraPagaConDividendoFinalDescontandoComision() throws ApuestaException {
        ServicioApuesta servicio = new ServicioApuesta();
        Jornada jornada = new Jornada(LocalDate.now());
        Carrera carrera = new Carrera(2, LocalDate.now(), jornada);
        carrera.agregarParticipante(new Caballo("A"), 1);
        carrera.agregarParticipante(new Caballo("B"), 2);
        carrera.abrir();
        jornada.getCarreras().add(carrera);
        servicio.agregarJornada(jornada);

        confirmar(servicio, carrera, 1, 110000, "Simple");
        confirmar(servicio, carrera, 2, 80000, "Simple");

        Jugador jugadorGanador = new Jugador("ganador", "1234", "Jugador Ganador", 50000);
        ConfirmarApuestaDto apuestaEnCurso = servicio.prepararApuesta(jugadorGanador, 2, 1, 10000, "Simple");

        assertEquals(1.5, apuestaEnCurso.getDividendoActual());
        assertEquals(15000, apuestaEnCurso.getMontoPotencial());

        servicio.confirmarApuesta(jugadorGanador, apuestaEnCurso);
        servicio.cerrarCarrera(2);
        servicio.finalizarCarrera(2, 1);

        Apuesta apuestaGanadora = jugadorGanador.getHistorialApuestas().get(0);
        assertEquals(15000, apuestaGanadora.getMontoPagado());
    }

    @Test
    void apuestaTripleUsaCostoYFactorDeModalidad() throws ApuestaException {
        ServicioApuesta servicio = new ServicioApuesta();
        Jornada jornada = new Jornada(LocalDate.now());
        Carrera carrera = new Carrera(3, LocalDate.now(), jornada);
        carrera.agregarParticipante(new Caballo("A"), 1);
        carrera.agregarParticipante(new Caballo("B"), 2);
        carrera.abrir();
        jornada.getCarreras().add(carrera);
        servicio.agregarJornada(jornada);

        confirmar(servicio, carrera, 1, 110000, "Simple");
        confirmar(servicio, carrera, 2, 80000, "Simple");

        Jugador jugadorGanador = new Jugador("triple", "1234", "Jugador Triple", 50000);
        ConfirmarApuestaDto apuestaEnCurso = servicio.prepararApuesta(jugadorGanador, 3, 1, 10000, "Triple");

        assertEquals("Triple", apuestaEnCurso.getTipoApuesta());
        assertEquals(15000, apuestaEnCurso.getMontoDebitar());
        assertEquals(45000, apuestaEnCurso.getMontoPotencial());

        servicio.confirmarApuesta(jugadorGanador, apuestaEnCurso);
        servicio.cerrarCarrera(3);
        servicio.finalizarCarrera(3, 1);

        Apuesta apuestaGanadora = jugadorGanador.getHistorialApuestas().get(0);
        assertEquals(45000, apuestaGanadora.getMontoPagado());
    }

    private void confirmar(ServicioApuesta servicio, Carrera carrera, int nroCaballo, double monto, String tipo)
            throws ApuestaException {
        Jugador jugador = new Jugador("jugador" + carrera.getNroCarrera() + nroCaballo + monto,
                "1234",
                "Jugador Demo",
                500000);
        ConfirmarApuestaDto apuesta = servicio.prepararApuesta(jugador, carrera.getNroCarrera(), nroCaballo, monto,
                tipo);
        servicio.confirmarApuesta(jugador, apuesta);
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
