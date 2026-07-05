package ort.edu.uy.obligatorioDA.dominio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Jornada {
    private LocalDate fechaJornada;
    private List<Carrera> carreras;

    public Jornada(LocalDate fechaJornada) {
        this.fechaJornada = fechaJornada;
        this.carreras = new ArrayList<>();
    }

    public double getTotalApostado() {
        double total = 0;

        for (Carrera carrera : carreras) {
            total += carrera.getTotalApostado();
        }

        return total;
    }

    public double getTotalPagado() {
        double total = 0;

        for (Carrera carrera : carreras) {
            total += carrera.getTotalPagado();
        }

        return total;
    }

    public double calcularComisiones(double porcentajeComision) {
        return getTotalApostado() * porcentajeComision;
    }

    public int contarCarrerasFinalizadas() {
        int cantidad = 0;

        for (Carrera carrera : carreras) {
            if (carrera.estaFinalizada()) {
                cantidad++;
            }
        }

        return cantidad;
    }

    public int contarCarrerasFaltanCorrer() {
        int cantidad = 0;

        for (Carrera carrera : carreras) {
            if (!carrera.estaFinalizada()) {
                cantidad++;
            }
        }

        return cantidad;
    }

    public List<Carrera> getCarrerasDisponiblesParaApostar() {
        List<Carrera> disponibles = new ArrayList<>();

        for (Carrera carrera : carreras) {
            if (carrera.estaDisponibleParaApostar()) {
                disponibles.add(carrera);
            }
        }

        return disponibles;
    }

    public List<Carrera> getCarrerasFinalizadas() {
        List<Carrera> finalizadas = new ArrayList<>();

        for (Carrera carrera : carreras) {
            if (carrera.estaFinalizada()) {
                finalizadas.add(carrera);
            }
        }

        return finalizadas;
    }

    public List<Carrera> getCarrerasNoFinalizadas() {
        List<Carrera> noFinalizadas = new ArrayList<>();

        for (Carrera carrera : carreras) {
            if (!carrera.estaFinalizada()) {
                noFinalizadas.add(carrera);
            }
        }

        return noFinalizadas;
    }
}
