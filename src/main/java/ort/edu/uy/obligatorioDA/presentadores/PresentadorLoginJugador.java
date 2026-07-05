package ort.edu.uy.obligatorioDA.presentadores;

import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ort.edu.uy.obligatorioDA.dominio.Jugador;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.servicios.fachada.FachadaServicios;

@RestController
@RequestMapping("/login-jugador")
@Scope("session")
public class PresentadorLoginJugador extends PresentadorLogin<Jugador> {

    private final FachadaServicios fachada = FachadaServicios.getInstancia();

    @Override
    protected String siguienteCU() {
        return "jugador/tablero-jugador.html";
    }

    @Override
    protected Jugador obtenerUsuario(String nombreUsuario, String contrasenia) throws ApuestaException {
        return fachada.loginJugador(nombreUsuario, contrasenia);
    }

    @Override
    protected String getLoginPage() {
        return "login.html";
    }

    @Override
    protected String getClaveSesion() {
        return "Jugador";
    }
}
