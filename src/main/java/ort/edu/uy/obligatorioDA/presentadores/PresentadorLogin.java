package ort.edu.uy.obligatorioDA.presentadores;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import ort.edu.uy.obligatorioDA.dominio.Usuario;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.servicios.fachada.FachadaServicios;
import ort.edu.uy.obligatorioDA.utils.Command;
import ort.edu.uy.obligatorioDA.utils.Commands;

public abstract class PresentadorLogin<U extends Usuario> {

    private final FachadaServicios fachada = FachadaServicios.getInstancia();

    @PostMapping("/login")
    public Commands login(HttpSession sesionHttp,
            @RequestParam String usuario,
            @RequestParam String contrasenia) {

        try {
            U usuarioLogueado = obtenerUsuario(usuario, contrasenia);

            sesionHttp.setAttribute(getClaveSesion(), usuarioLogueado);

            return Command.lista(new Command("loginExitoso", siguienteCU()));

        } catch (ApuestaException e) {

            if ("El administrador ya tiene una sesion activa".equals(e.getMessage())) {
                return Command.lista(new Command("mensaje", e.getMessage()));
            }

            return Command.lista(new Command("mensaje", "Acceso denegado"));
        }
    }

    @PostMapping("/logout")
    public Commands logout(HttpSession sesionHttp) {

        Usuario usuario = (Usuario) sesionHttp.getAttribute(getClaveSesion());

        if (usuario != null) {
            fachada.logout(usuario);
            sesionHttp.removeAttribute(getClaveSesion());
        }

        sesionHttp.invalidate();

        return Command.lista(new Command("usuarioNoAutenticado", getLoginPage()));
    }

    protected abstract String siguienteCU();

    protected abstract U obtenerUsuario(String nombreUsuario, String contrasenia) throws ApuestaException;

    protected abstract String getLoginPage();

    protected abstract String getClaveSesion();
}
