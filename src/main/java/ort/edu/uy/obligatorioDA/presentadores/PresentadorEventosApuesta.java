package ort.edu.uy.obligatorioDA.presentadores;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.servlet.http.HttpSession;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.servicios.fachada.FachadaServicios;
import ort.edu.uy.obligatorioDA.utils.Observable;
import ort.edu.uy.obligatorioDA.utils.Observador;

@RestController
@RequestMapping("/apuestas")
public class PresentadorEventosApuesta {

    @GetMapping(path = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter escucharEventos(HttpSession sesionHttp) throws ApuestaException {
        validarSesion(sesionHttp);

        SseEmitter emitter = new SseEmitter(0L);
        FachadaServicios fachada = FachadaServicios.getInstancia();

        Observador observador = new Observador() {
            @Override
            public void actualizar(Observable origen, Object evento) {
                try {
                    emitter.send(SseEmitter.event()
                            .name("apuestas")
                            .data("actualizacion"));
                } catch (IOException | IllegalStateException e) {
                    fachada.eliminarObservadorApuestas(this);
                    emitter.complete();
                }
            }
        };

        fachada.agregarObservadorApuestas(observador);
        emitter.onCompletion(() -> fachada.eliminarObservadorApuestas(observador));
        emitter.onTimeout(() -> fachada.eliminarObservadorApuestas(observador));
        emitter.onError(error -> fachada.eliminarObservadorApuestas(observador));

        try {
            emitter.send(SseEmitter.event().name("conectado").data("ok"));
        } catch (IOException e) {
            fachada.eliminarObservadorApuestas(observador);
            emitter.completeWithError(e);
        }

        return emitter;
    }

    private void validarSesion(HttpSession sesionHttp) throws ApuestaException {
        if (sesionHttp.getAttribute("Administrador") != null || sesionHttp.getAttribute("Jugador") != null) {
            return;
        }
        throw new ApuestaException("Debe iniciar sesion");
    }
}