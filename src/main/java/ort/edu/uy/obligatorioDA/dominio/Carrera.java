package ort.edu.uy.obligatorioDA.dominio;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.utils.Observable;

@Getter
@Setter
public class Carrera extends Observable {
    private int nroCarrera;
    private String nombre;
    private LocalDate fechaCarrera;
    private List<CaballoParticipante> participantes;
    private List<Apuesta> apuestas;
    private EstadosCarrera estado;
    private Jornada jornada;
    private LocalTime horaFin;

    public Carrera(int nroCarrera, LocalDate fechaCarrera, Jornada jornada) {
        this(nroCarrera, "Carrera " + nroCarrera, fechaCarrera, jornada);
    }

    public Carrera(int nroCarrera, String nombre, LocalDate fechaCarrera, Jornada jornada) {
        this.nroCarrera = nroCarrera;
        this.nombre = nombre;
        this.fechaCarrera = fechaCarrera;
        this.jornada = jornada;
        this.participantes = new ArrayList<>();
        this.apuestas = new ArrayList<>();
        this.estado = EstadosCarrera.DEFINIDA;
    }

    public void agregarParticipante(Caballo caballo, int numeroSilleta) {
        this.participantes.add(new CaballoParticipante(caballo, numeroSilleta, this));
    }

    public void agregarParticipante(Caballo caballo, int numeroSilleta, double dividendoActual) {
        this.participantes.add(new CaballoParticipante(caballo, numeroSilleta, this, dividendoActual));
    }

    public Optional<CaballoParticipante> buscarParticipante(int numeroSilleta) {
        return this.participantes.stream()
                .filter(participante -> participante.getNumeroSilleta() == numeroSilleta)
                .findFirst();
    }

    public void agregarApuesta(Apuesta apuesta) {
        apuesta.setCarrera(this);
        this.apuestas.add(apuesta);
        avisar(this);
    }

    public boolean estaFinalizada() {
        return EstadosCarrera.FINALIZADA.equals(this.estado);
    }

    public boolean estaDisponibleParaApostar() {
        return EstadosCarrera.ABIERTA.equals(this.estado) || EstadosCarrera.ESTABLE.equals(this.estado);
    }

    public void abrir() throws ApuestaException {
        if (!EstadosCarrera.DEFINIDA.equals(this.estado)) {
            throw new ApuestaException("No se puede abrir esta carrera");
        }

        for (CaballoParticipante participante : participantes) {
            participante.invalidarDividendo();
        }
        this.estado = EstadosCarrera.ABIERTA;
        avisar(this);
    }

    public void cerrar() throws ApuestaException {
        if (!EstadosCarrera.ESTABLE.equals(this.estado)) {
            throw new ApuestaException("No es posible cerrar esta carrera");
        }

        this.estado = EstadosCarrera.CERRADA;
        avisar(this);
    }

    public void finalizar(int nroCaballoGanador) throws ApuestaException {
        if (!EstadosCarrera.CERRADA.equals(this.estado)) {
            throw new ApuestaException("No se puede finalizar esta carrera");
        }

        CaballoParticipante ganador = buscarParticipante(nroCaballoGanador).orElse(null);
        if (ganador == null) {
            throw new ApuestaException("Debe indicar el caballo ganador de la carrera");
        }

        for (CaballoParticipante participante : participantes) {
            participante.setPosicion(0);
        }
        ganador.setPosicion(1);
        this.horaFin = LocalTime.now();
        this.estado = EstadosCarrera.FINALIZADA;
        avisar(this);
    }

    public int getCantidadCaballos() {
        return this.participantes.size();
    }

    public int getCantidadApuestas() {
        return this.apuestas.size();
    }

    public double getTotalApostado() {
        return this.apuestas.stream()
                .filter(apuesta -> !"Descartada".equals(apuesta.obtenerEstado()))
                .mapToDouble(Apuesta::getMonto)
                .sum();
    }

    public double getTotalPagado() {
        return this.apuestas.stream()
                .mapToDouble(Apuesta::getMontoPagado)
                .sum();
    }

    public Optional<CaballoParticipante> getGanador() {
        return this.participantes.stream()
                .filter(participante -> participante.getPosicion() == 1)
                .findFirst();
    }

    public double calcularTotalApostadoCaballo(int nroCaballo) {
        double total = 0;

        for (Apuesta apuesta : apuestas) {
            if (apuesta.getNroRegistrodeCaballo() == nroCaballo
                    && !"Descartada".equals(apuesta.obtenerEstado())) {
                total += apuesta.getMonto();
            }
        }

        return total;
    }

    public int contarApuestasCaballo(int nroCaballo) {
        int cantidad = 0;

        for (Apuesta apuesta : apuestas) {
            if (apuesta.getNroRegistrodeCaballo() == nroCaballo
                    && !"Descartada".equals(apuesta.obtenerEstado())) {
                cantidad++;
            }
        }

        return cantidad;
    }

    public void actualizarDividendos(double porcentajeComision) {
        double pozo = getTotalApostado();

        for (CaballoParticipante participante : participantes) {
            double apostadoAlCaballo = calcularTotalApostadoCaballo(participante.getNumeroSilleta());
            double dividendoCalculado = calcularDividendo(pozo, apostadoAlCaballo, porcentajeComision);
            participante.setDividendoActual(dividendoCalculado);
        }

        actualizarEstadoPorDividendos();
        avisar(this);
    }

    public double calcularDividendoFinal(CaballoParticipante participante, double porcentajeComision) {
        double dividendo = calcularDividendo(getTotalApostado(),
                calcularTotalApostadoCaballo(participante.getNumeroSilleta()),
                porcentajeComision);
        return dividendo > 1 ? dividendo : participante.getDividendoActual();
    }

    public static double calcularDividendo(double pozo, double apostadoAlCaballo, double porcentajeComision) {
        if (apostadoAlCaballo <= 0) {
            return 0;
        }

        double montoARepartir = pozo * (1 - porcentajeComision);
        double dividendo = montoARepartir / apostadoAlCaballo;

        if (dividendo <= 1) {
            return 0;
        }
        return dividendo;
    }

    private void actualizarEstadoPorDividendos() {
        if (!EstadosCarrera.ABIERTA.equals(this.estado) && !EstadosCarrera.ESTABLE.equals(this.estado)) {
            return;
        }

        this.estado = todosLosDividendosValidos() ? EstadosCarrera.ESTABLE : EstadosCarrera.ABIERTA;
    }

    private boolean todosLosDividendosValidos() {
        if (participantes.isEmpty()) {
            return false;
        }

        for (CaballoParticipante participante : participantes) {
            if (contarApuestasCaballo(participante.getNumeroSilleta()) == 0
                    || !participante.tieneDividendoValido()) {
                return false;
            }
        }

        return true;
    }
}
