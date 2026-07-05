package ort.edu.uy.obligatorioDA.presentadores;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import ort.edu.uy.obligatorioDA.dominio.Administrador;
import ort.edu.uy.obligatorioDA.dtos.GestionarCarreraDto;
import ort.edu.uy.obligatorioDA.dtos.TableroAdministradorDto;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.servicios.fachada.FachadaServicios;
import ort.edu.uy.obligatorioDA.utils.Command;
import ort.edu.uy.obligatorioDA.utils.Commands;

@RestController
@RequestMapping("/admin/apuestas")
public class PresentadorApuesta {
    private static final String CLAVE_CARRERA_SELECCIONADA = "CarreraSeleccionada";

    @GetMapping("/tablero")
    public Commands obtenerTablero(HttpSession sesionHttp) throws ApuestaException {
        validarAdministrador(sesionHttp);
        TableroAdministradorDto tablero = FachadaServicios.getInstancia().obtenerTableroAdministrador();
        return Command.lista(new Command("mostrarTableroAdministrador", tablero));
    }

    @GetMapping("/tablero/jornada")
    public Commands obtenerTableroPorJornada(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            HttpSession sesionHttp) throws ApuestaException {

        validarAdministrador(sesionHttp);
        TableroAdministradorDto tablero = FachadaServicios.getInstancia().obtenerTableroAdministrador(fecha);
        return Command.lista(new Command("mostrarTableroAdministrador", tablero));
    }

    @PostMapping("/carreras/{nroCarrera}/gestionar")
    public Commands gestionarCarrera(@PathVariable int nroCarrera, HttpSession sesionHttp)
            throws ApuestaException {

        validarAdministrador(sesionHttp);
        FachadaServicios.getInstancia().obtenerGestionCarrera(nroCarrera);
        sesionHttp.setAttribute(CLAVE_CARRERA_SELECCIONADA, nroCarrera);
        return Command.lista(new Command("abrirGestionCarrera", "admin/gestionar-carrera.html"));
    }

    @GetMapping("/carreras/gestion")
    public Commands obtenerCarreraSeleccionada(HttpSession sesionHttp) throws ApuestaException {
        validarAdministrador(sesionHttp);
        int nroCarrera = obtenerNumeroCarreraSeleccionada(sesionHttp);
        GestionarCarreraDto carrera = FachadaServicios.getInstancia().obtenerGestionCarrera(nroCarrera);
        return Command.lista(new Command("mostrarGestionCarrera", carrera));
    }

    @PostMapping("/carreras/gestion/abrir")
    public Commands abrirCarrera(HttpSession sesionHttp) throws ApuestaException {
        validarAdministrador(sesionHttp);
        int nroCarrera = obtenerNumeroCarreraSeleccionada(sesionHttp);
        GestionarCarreraDto carrera = FachadaServicios.getInstancia().abrirCarrera(nroCarrera);
        return Command.lista(
                new Command("mostrarGestionCarrera", carrera),
                new Command("mensaje", "Carrera abierta"));
    }

    @PostMapping("/carreras/gestion/cerrar")
    public Commands cerrarCarrera(HttpSession sesionHttp) throws ApuestaException {
        validarAdministrador(sesionHttp);
        int nroCarrera = obtenerNumeroCarreraSeleccionada(sesionHttp);
        GestionarCarreraDto carrera = FachadaServicios.getInstancia().cerrarCarrera(nroCarrera);
        return Command.lista(
                new Command("mostrarGestionCarrera", carrera),
                new Command("mensaje", "Carrera cerrada"));
    }

    @PostMapping("/carreras/gestion/finalizar")
    public Commands finalizarCarrera(@RequestParam int nroCaballoGanador, HttpSession sesionHttp)
            throws ApuestaException {

        validarAdministrador(sesionHttp);
        int nroCarrera = obtenerNumeroCarreraSeleccionada(sesionHttp);
        GestionarCarreraDto carrera = FachadaServicios.getInstancia().finalizarCarrera(nroCarrera, nroCaballoGanador);
        return Command.lista(
                new Command("mostrarGestionCarrera", carrera),
                new Command("mensaje", "Carrera finalizada"));
    }

    private Administrador validarAdministrador(HttpSession sesionHttp) throws ApuestaException {
        Object usuario = sesionHttp.getAttribute("Administrador");
        if (usuario instanceof Administrador administrador) {
            return administrador;
        }
        throw new ApuestaException("Debe iniciar sesion como administrador");
    }

    private int obtenerNumeroCarreraSeleccionada(HttpSession sesionHttp) throws ApuestaException {
        Object nroCarrera = sesionHttp.getAttribute(CLAVE_CARRERA_SELECCIONADA);
        if (nroCarrera instanceof Integer numero) {
            return numero;
        }
        throw new ApuestaException("No hay carrera seleccionada");
    }
}
