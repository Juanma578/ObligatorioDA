package ort.edu.uy.obligatorioDA;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import ort.edu.uy.obligatorioDA.dominio.Administrador;
import ort.edu.uy.obligatorioDA.dominio.Apuesta;
import ort.edu.uy.obligatorioDA.dominio.Caballo;
import ort.edu.uy.obligatorioDA.dominio.Carrera;
import ort.edu.uy.obligatorioDA.dominio.Jornada;
import ort.edu.uy.obligatorioDA.dominio.Jugador;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.servicios.fachada.FachadaServicios;

@SpringBootApplication
public class ObligatorioDaApplication {

    private static final double PORCENTAJE_COMISION = 0.10;

    public static void main(String[] args) {
        precargarDatos();
        SpringApplication.run(ObligatorioDaApplication.class, args);
    }

    private static void precargarDatos() {
        FachadaServicios fachada = FachadaServicios.getInstancia();

        Administrador admin1 = new Administrador("a1", "a1", "Usuario Administrador");
        Administrador admin2 = new Administrador("a2", "a2", "Segundo Administrador");

        Jugador jugador1 = new Jugador("j1", "j1", "Usuario Jugador", 2000);
        Jugador jugador2 = new Jugador("j2", "j2", "Segundo Jugador", 3000);
        Jugador jugadorDemo = new Jugador("cm", "cm", "Carlos Andres Mendez", 14850);

        fachada.agregar(admin1);
        fachada.agregar(admin2);
        fachada.agregar(jugador1);
        fachada.agregar(jugador2);
        fachada.agregar(jugadorDemo);

        List<Jugador> apostadores = crearApostadores(fachada);
        precargarJornadas(fachada, apostadores);
    }

    private static List<Jugador> crearApostadores(FachadaServicios fachada) {
        List<Jugador> jugadores = new ArrayList<>();

        for (int i = 1; i <= 20; i++) {
            String usuario = String.format("p%02d", i);
            Jugador jugador = new Jugador(usuario, usuario, "Apostador " + i, 500000);
            jugadores.add(jugador);
            fachada.agregar(jugador);
        }

        return jugadores;
    }

    private static void precargarJornadas(FachadaServicios fachada, List<Jugador> apostadores) {
        try {
            LocalDate hoy = LocalDate.now();

            Jornada jornadaAnterior = new Jornada(hoy.minusWeeks(1));
            jornadaAnterior.getCarreras().add(crearCarreraCerrada(5, "Clasico de la Semana Anterior", jornadaAnterior,
                    apostadores));
            jornadaAnterior.getCarreras().add(crearCarreraCerrada(6, "Premio Historico", jornadaAnterior,
                    apostadores));
            fachada.agregarJornada(jornadaAnterior);

            Jornada jornadaHoy = new Jornada(hoy);
            jornadaHoy.getCarreras().add(crearCarreraDefinida(1, "Gran Premio del Litoral", jornadaHoy));
            jornadaHoy.getCarreras().add(crearCarreraDefinida(2, "Clasico Rio de la Plata", jornadaHoy));
            jornadaHoy.getCarreras().add(crearCarreraDefinida(3, "Copa San Martin", jornadaHoy));
            jornadaHoy.getCarreras().add(crearCarreraAbierta(4, "Premio del Dia", jornadaHoy));
            jornadaHoy.getCarreras().add(crearCarreraEstable(8, "Copa Estable", jornadaHoy, apostadores));
            fachada.agregarJornada(jornadaHoy);

            Jornada jornadaFutura = new Jornada(hoy.plusWeeks(1));
            jornadaFutura.getCarreras().add(crearCarreraDefinida(7, "Gran Premio Futuro", jornadaFutura));
            fachada.agregarJornada(jornadaFutura);
        } catch (ApuestaException e) {
            throw new IllegalStateException("No se pudieron precargar las carreras", e);
        }
    }

    private static Carrera crearCarreraDefinida(int numero, String nombre, Jornada jornada) {
        Carrera carrera = new Carrera(numero, nombre, jornada.getFechaJornada(), jornada);
        agregarCaballosBase(carrera);
        return carrera;
    }

    private static Carrera crearCarreraAbierta(int numero, String nombre, Jornada jornada) throws ApuestaException {
        Carrera carrera = crearCarreraDefinida(numero, nombre, jornada);
        carrera.abrir();
        return carrera;
    }

    private static Carrera crearCarreraEstable(int numero, String nombre, Jornada jornada, List<Jugador> apostadores)
            throws ApuestaException {
        Carrera carrera = crearCarreraAbierta(numero, nombre, jornada);
        registrarApuestasParaTodosLosCaballos(carrera, apostadores);
        carrera.actualizarDividendos(PORCENTAJE_COMISION);
        return carrera;
    }

    private static Carrera crearCarreraCerrada(int numero, String nombre, Jornada jornada, List<Jugador> apostadores)
            throws ApuestaException {
        Carrera carrera = crearCarreraEstable(numero, nombre, jornada, apostadores);
        carrera.cerrar();
        return carrera;
    }

    private static void agregarCaballosBase(Carrera carrera) {
        carrera.agregarParticipante(new Caballo("Relampago Celeste"), 1);
        carrera.agregarParticipante(new Caballo("Fuerza Nortena"), 2);
        carrera.agregarParticipante(new Caballo("Sombra de Luna"), 3);
        carrera.agregarParticipante(new Caballo("El Paisano"), 4);
        carrera.agregarParticipante(new Caballo("Tormenta del Sur"), 5);
        carrera.agregarParticipante(new Caballo("Chasqui Real"), 6);
    }

    private static void registrarApuestasParaTodosLosCaballos(Carrera carrera, List<Jugador> apostadores) {
        for (int nroCaballo = 1; nroCaballo <= carrera.getCantidadCaballos(); nroCaballo++) {
            for (int i = 0; i < 12; i++) {
                Jugador jugador = apostadores.get((nroCaballo + i) % apostadores.size());
                registrarApuestaPrecarga(jugador, carrera, nroCaballo, 1000, "Simple");
            }
        }
    }

    private static void registrarApuestaPrecarga(Jugador jugador, Carrera carrera, int nroCaballo, double monto,
            String tipo) {
        Apuesta apuesta = new Apuesta(monto, nroCaballo, jugador, carrera, tipo);
        carrera.agregarApuesta(apuesta);
        jugador.agregarApuesta(apuesta);
    }
}
