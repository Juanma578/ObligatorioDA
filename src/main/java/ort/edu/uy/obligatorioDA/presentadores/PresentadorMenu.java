package ort.edu.uy.obligatorioDA.presentadores;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import ort.edu.uy.obligatorioDA.dominio.Usuario;
import ort.edu.uy.obligatorioDA.utils.Command;
import ort.edu.uy.obligatorioDA.utils.Commands;

@RestController
@RequestMapping("/menu")
public class PresentadorMenu {
    @GetMapping("/vistaConectada")
    public Commands vistaConectada(HttpSession sesionHttp) {
        Usuario usuario = (Usuario) sesionHttp.getAttribute("Jugador");
        if (usuario == null) {
            return Command.lista(new Command("usuarioNoAutenticado", "login.html"));
        }

        return Command.lista(new Command("nombreCompleto", usuario.getNombre()));
    }
}
