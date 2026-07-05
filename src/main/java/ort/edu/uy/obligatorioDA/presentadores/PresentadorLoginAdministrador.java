package ort.edu.uy.obligatorioDA.presentadores;

import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ort.edu.uy.obligatorioDA.dominio.Administrador;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.servicios.fachada.FachadaServicios;

@RestController
@RequestMapping("/login-admin")
@Scope("session")
public class PresentadorLoginAdministrador extends PresentadorLogin<Administrador> {

    private final FachadaServicios fachada = FachadaServicios.getInstancia();

    @Override
    protected String siguienteCU() {
        return "admin/tablero-administrador.html";
    }

    @Override
    protected Administrador obtenerUsuario(String nombreUsuario, String contrasenia) throws ApuestaException {
        return fachada.loginAdministrador(nombreUsuario, contrasenia);
    }

    @Override
    protected String getLoginPage() {
        return "loginAdmin.html";
    }

    @Override
    protected String getClaveSesion() {
        return "Administrador";
    }
}
