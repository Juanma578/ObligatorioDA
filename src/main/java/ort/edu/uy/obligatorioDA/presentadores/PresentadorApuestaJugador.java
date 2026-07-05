package ort.edu.uy.obligatorioDA.presentadores;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import ort.edu.uy.obligatorioDA.dominio.Jugador;
import ort.edu.uy.obligatorioDA.dtos.ConfirmarApuestaDto;
import ort.edu.uy.obligatorioDA.dtos.TableroUsuarioDto;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.servicios.fachada.FachadaServicios;
import ort.edu.uy.obligatorioDA.utils.Command;
import ort.edu.uy.obligatorioDA.utils.Commands;

@RestController
@RequestMapping("/jugador/apuestas")
public class PresentadorApuestaJugador {

    private static final String CLAVE_JUGADOR = "Jugador";
    private static final String CLAVE_APUESTA_EN_CURSO = "ApuestaEnCurso";

    @GetMapping("/tablero")
    public Commands obtenerTablero(HttpSession sesionHttp) throws ApuestaException {
        Jugador jugador = validarJugador(sesionHttp);
        TableroUsuarioDto tablero = FachadaServicios.getInstancia().obtenerTableroUsuario(jugador);
        return Command.lista(new Command("mostrarTableroUsuario", tablero));
    }

    @PostMapping("/preparar")
    public Commands prepararApuesta(
            @RequestParam int nroCarrera,
            @RequestParam int nroCaballo,
            @RequestParam double monto,
            @RequestParam(defaultValue = "Simple") String tipoApuesta,
            HttpSession sesionHttp) throws ApuestaException {

        Jugador jugador = validarJugador(sesionHttp);
        ConfirmarApuestaDto apuesta = FachadaServicios.getInstancia()
                .prepararApuesta(jugador, nroCarrera, nroCaballo, monto, tipoApuesta);

        sesionHttp.setAttribute(CLAVE_APUESTA_EN_CURSO, apuesta);

        return Command.lista(new Command("apuestaPreparada", "jugador/confirmar-apuesta.html"));
    }

    @GetMapping("/confirmacion")
    public Commands obtenerConfirmacion(HttpSession sesionHttp) throws ApuestaException {
        validarJugador(sesionHttp);
        ConfirmarApuestaDto apuesta = obtenerApuestaEnCurso(sesionHttp);
        return Command.lista(new Command("mostrarApuestaEnCurso", apuesta));
    }

    @PostMapping("/confirmar")
    public Commands confirmarApuesta(@RequestParam String contrasenia, HttpSession sesionHttp)
            throws ApuestaException {

        Jugador jugador = validarJugador(sesionHttp);
        if (!jugador.esContrasenaValida(contrasenia)) {
            throw new ApuestaException("Contrasena incorrecta");
        }

        ConfirmarApuestaDto apuesta = obtenerApuestaEnCurso(sesionHttp);
        FachadaServicios.getInstancia().confirmarApuesta(jugador, apuesta);
        sesionHttp.removeAttribute(CLAVE_APUESTA_EN_CURSO);

        return Command.lista(new Command("apuestaConfirmada", "jugador/tablero-jugador.html"));
    }

    @PostMapping("/descartar")
    public Commands descartarApuesta(HttpSession sesionHttp) throws ApuestaException {
        Jugador jugador = validarJugador(sesionHttp);
        ConfirmarApuestaDto apuesta = obtenerApuestaEnCurso(sesionHttp);
        FachadaServicios.getInstancia().descartarApuesta(jugador, apuesta);
        sesionHttp.removeAttribute(CLAVE_APUESTA_EN_CURSO);
        return Command.lista(new Command("apuestaDescartada", "jugador/tablero-jugador.html"));
    }

    private Jugador validarJugador(HttpSession sesionHttp) throws ApuestaException {
        Object usuario = sesionHttp.getAttribute(CLAVE_JUGADOR);
        if (usuario instanceof Jugador jugador) {
            return jugador;
        }
        throw new ApuestaException("Debe iniciar sesion como jugador");
    }

    private ConfirmarApuestaDto obtenerApuestaEnCurso(HttpSession sesionHttp) throws ApuestaException {
        Object apuesta = sesionHttp.getAttribute(CLAVE_APUESTA_EN_CURSO);
        if (apuesta instanceof ConfirmarApuestaDto apuestaEnCurso) {
            return apuestaEnCurso;
        }
        throw new ApuestaException("No hay una apuesta pendiente de confirmacion");
    }
}
