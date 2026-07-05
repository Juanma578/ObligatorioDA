package ort.edu.uy.obligatorioDA.servicios;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import ort.edu.uy.obligatorioDA.dominio.Apuesta;
import ort.edu.uy.obligatorioDA.dominio.CaballoParticipante;
import ort.edu.uy.obligatorioDA.dominio.Carrera;
import ort.edu.uy.obligatorioDA.dominio.Confirmada;
import ort.edu.uy.obligatorioDA.dominio.Descartada;
import ort.edu.uy.obligatorioDA.dominio.Estado;
import ort.edu.uy.obligatorioDA.dominio.Jornada;
import ort.edu.uy.obligatorioDA.dominio.Jugador;
import ort.edu.uy.obligatorioDA.dtos.ApuestaDto;
import ort.edu.uy.obligatorioDA.dtos.CaballoParticipanteDto;
import ort.edu.uy.obligatorioDA.dtos.CarreraDto;
import ort.edu.uy.obligatorioDA.dtos.CarreraFinalizadaDto;
import ort.edu.uy.obligatorioDA.dtos.CarreraPendienteDto;
import ort.edu.uy.obligatorioDA.dtos.CarreraUsuarioDto;
import ort.edu.uy.obligatorioDA.dtos.ConfirmarApuestaDto;
import ort.edu.uy.obligatorioDA.dtos.GestionarCarreraDto;
import ort.edu.uy.obligatorioDA.dtos.GestionarCarreraDto.CaballoGestionDto;
import ort.edu.uy.obligatorioDA.dtos.TableroAdministradorDto;
import ort.edu.uy.obligatorioDA.dtos.TableroUsuarioDto;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;
import ort.edu.uy.obligatorioDA.dominio.modalidades.ModalidadApuesta;
import ort.edu.uy.obligatorioDA.dominio.modalidades.Simple;
import ort.edu.uy.obligatorioDA.dominio.modalidades.Super;
import ort.edu.uy.obligatorioDA.dominio.modalidades.Triple;
import ort.edu.uy.obligatorioDA.utils.Observable;
import ort.edu.uy.obligatorioDA.utils.Observador;

public class ServicioApuesta extends Observable implements Observador {
    private static final double PORCENTAJE_COMISION = 0.10;
    private static final Estado ESTRATEGIA_CONFIRMAR = new Confirmada();
    private static final Estado ESTRATEGIA_DESCARTAR = new Descartada();

    private List<Jornada> jornadas;
    private List<ModalidadApuesta> modalidades;

    public ServicioApuesta() {
        this.jornadas = new ArrayList<>();
        this.modalidades = List.of(new Simple(), new Triple(), new Super());
    }

    public void agregarJornada(Jornada jornada) {
        this.jornadas.add(jornada);
        for (Carrera carrera : jornada.getCarreras()) {
            carrera.agregarObservador(this);
        }
    }

    @Override
    public void actualizar(Observable origen, Object evento) {
        avisar(evento);
    }

    public TableroAdministradorDto obtenerTableroAdministrador() throws ApuestaException {
        return armarTablero(obtenerJornadaActual());
    }

    public TableroAdministradorDto obtenerTableroAdministrador(LocalDate fecha) throws ApuestaException {
        return armarTablero(obtenerJornadaPorFecha(fecha));
    }

    public CarreraDto obtenerCarreraParaGestion(int nroCarrera) throws ApuestaException {
        Carrera carrera = buscarCarreraPorNumero(nroCarrera);

        if (carrera == null) {
            throw new ApuestaException("No existe la carrera indicada");
        }

        return new CarreraDto(
                carrera.getNroCarrera(),
                carrera.getFechaCarrera(),
                carrera.getHoraFin(),
                carrera.getEstado(),
                carrera.getCantidadCaballos(),
                carrera.getTotalApostado(),
                carrera.getCantidadApuestas());
    }

    public GestionarCarreraDto obtenerGestionCarrera(int nroCarrera) throws ApuestaException {
        Carrera carrera = obtenerCarreraExistente(nroCarrera);
        return crearGestionarCarreraDto(carrera);
    }

    public GestionarCarreraDto abrirCarrera(int nroCarrera) throws ApuestaException {
        Carrera carrera = obtenerCarreraExistente(nroCarrera);
        carrera.abrir();
        return crearGestionarCarreraDto(carrera);
    }

    public GestionarCarreraDto cerrarCarrera(int nroCarrera) throws ApuestaException {
        Carrera carrera = obtenerCarreraExistente(nroCarrera);
        carrera.cerrar();
        return crearGestionarCarreraDto(carrera);
    }

    public GestionarCarreraDto finalizarCarrera(int nroCarrera, int nroCaballoGanador) throws ApuestaException {
        Carrera carrera = obtenerCarreraExistente(nroCarrera);

        CaballoParticipante ganador = buscarParticipanteEnCarrera(carrera, nroCaballoGanador);
        if (ganador == null) {
            throw new ApuestaException("Debe indicar el caballo ganador de la carrera");
        }

        pagarApuestasGanadoras(carrera, ganador);
        carrera.finalizar(nroCaballoGanador);
        return crearGestionarCarreraDto(carrera);
    }

    public TableroUsuarioDto obtenerTableroUsuario(Jugador jugador) throws ApuestaException {
        Jornada jornada = obtenerJornadaActual();
        TableroUsuarioDto tablero = new TableroUsuarioDto();

        tablero.setNombreJugador(jugador.getNombre());
        tablero.setIniciales(jugador.getIniciales());
        tablero.setSaldoActual(jugador.getSaldo());
        tablero.setTotalApostado(jugador.getTotalApostado());
        tablero.setTotalGanado(jugador.getTotalGanado());
        tablero.setCarrerasDisponibles(obtenerCarrerasDisponibles(jornada));
        tablero.setMisApuestas(obtenerApuestasJugador(jugador));

        return tablero;
    }

    public ConfirmarApuestaDto prepararApuesta(Jugador jugador, int nroCarrera, int nroCaballo, double monto,
            String tipoApuesta) throws ApuestaException {

        if (monto <= 0) {
            throw new ApuestaException("El monto debe ser mayor a cero");
        }

        ModalidadApuesta modalidad = obtenerModalidad(tipoApuesta);
        double montoDebitar = modalidad.calcularCosto(monto);

        if (jugador.getSaldo() < montoDebitar) {
            throw new ApuestaException("Saldo insuficiente");
        }

        Carrera carrera = buscarCarreraDisponible(nroCarrera);
        CaballoParticipante caballo = buscarParticipanteEnCarrera(carrera, nroCaballo);

        if (caballo == null) {
            throw new ApuestaException("No existe el caballo indicado en la carrera");
        }

        double dividendo = calcularDividendoSimulado(carrera, nroCaballo, monto);
        double apostadoAlCaballo = carrera.calcularTotalApostadoCaballo(nroCaballo) + monto;
        double montoPotencial = modalidad.calcularPago(monto, dividendo, apostadoAlCaballo);

        return new ConfirmarApuestaDto(
                carrera.getNroCarrera(),
                carrera.getNombre(),
                caballo.getNumeroSilleta(),
                caballo.getCaballo().getNombre(),
                modalidad.getNombre(),
                dividendo,
                monto,
                montoDebitar,
                montoPotencial);
    }

    public void confirmarApuesta(Jugador jugador, ConfirmarApuestaDto apuestaEnCurso) throws ApuestaException {
        procesarApuesta(jugador, apuestaEnCurso, ESTRATEGIA_CONFIRMAR);
    }

    public void descartarApuesta(Jugador jugador, ConfirmarApuestaDto apuestaEnCurso) throws ApuestaException {
        procesarApuesta(jugador, apuestaEnCurso, ESTRATEGIA_DESCARTAR);
    }

    private void procesarApuesta(Jugador jugador, ConfirmarApuestaDto apuestaEnCurso,
            Estado estrategia) throws ApuestaException {
        if (apuestaEnCurso == null) {
            throw new ApuestaException("No hay una apuesta pendiente de confirmacion");
        }

        Carrera carrera = buscarCarreraDisponible(apuestaEnCurso.getNumeroCarrera());
        CaballoParticipante caballo = buscarParticipanteEnCarrera(carrera, apuestaEnCurso.getNumeroCaballo());

        if (caballo == null) {
            throw new ApuestaException("No existe el caballo indicado en la carrera");
        }

        Apuesta apuesta = estrategia.procesar(jugador, carrera, apuestaEnCurso);

        if (estrategia.debeRegistrarApuesta()) {
            carrera.agregarApuesta(apuesta);
            jugador.agregarApuesta(apuesta);
            actualizarDividendos(carrera);
        }
        avisar(apuesta);
    }

    private List<CarreraUsuarioDto> obtenerCarrerasDisponibles(Jornada jornada) {
        List<Carrera> carrerasDisponibles = jornada.getCarrerasDisponiblesParaApostar();

        ordenarCarrerasPorNumeroAscendente(carrerasDisponibles);

        List<CarreraUsuarioDto> carrerasDto = new ArrayList<>();
        for (Carrera carrera : carrerasDisponibles) {
            CarreraUsuarioDto carreraDto = new CarreraUsuarioDto(
                    carrera.getNroCarrera(),
                    carrera.getNombre(),
                    carrera.getFechaCarrera(),
                    obtenerCaballos(carrera));

            carrerasDto.add(carreraDto);
        }

        return carrerasDto;
    }

    private List<CaballoParticipanteDto> obtenerCaballos(Carrera carrera) {
        List<CaballoParticipante> participantes = new ArrayList<>(carrera.getParticipantes());
        ordenarCaballosPorNumeroAscendente(participantes);

        List<CaballoParticipanteDto> caballosDto = new ArrayList<>();
        for (CaballoParticipante participante : participantes) {
            CaballoParticipanteDto caballoDto = new CaballoParticipanteDto(
                    participante.getNumeroSilleta(),
                    participante.getCaballo().getNombre(),
                    participante.getDividendoActual());

            caballosDto.add(caballoDto);
        }

        return caballosDto;
    }

    private List<ApuestaDto> obtenerApuestasJugador(Jugador jugador) {
        List<Apuesta> apuestas = new ArrayList<>(jugador.getHistorialApuestas());
        ordenarApuestasJugador(apuestas);

        List<ApuestaDto> apuestasDto = new ArrayList<>();
        for (Apuesta apuesta : apuestas) {
            apuestasDto.add(crearApuestaDto(apuesta));
        }

        return apuestasDto;
    }

    private ApuestaDto crearApuestaDto(Apuesta apuesta) {
        Carrera carrera = apuesta.getCarrera();
        CaballoParticipante caballo = buscarParticipanteEnCarrera(carrera, apuesta.getNroRegistrodeCaballo());
        String nombreCaballo = "";

        if (caballo != null) {
            nombreCaballo = caballo.getCaballo().getNombre();
        }

        return new ApuestaDto(
                carrera.getFechaCarrera(),
                carrera.getNroCarrera(),
                carrera.getNombre(),
                apuesta.getNroRegistrodeCaballo(),
                nombreCaballo,
                apuesta.getMonto(),
                apuesta.getTipoApuesta(),
                apuesta.calcularDividendoCobrado(),
                apuesta.getMontoPagado(),
                apuesta.obtenerEstadoParaJugador());
    }

    private Carrera buscarCarreraDisponible(int nroCarrera) throws ApuestaException {
        Carrera carrera = buscarCarreraPorNumero(nroCarrera);

        if (carrera == null) {
            throw new ApuestaException("No existe la carrera indicada");
        }

        if (!carrera.estaDisponibleParaApostar()) {
            throw new ApuestaException("La carrera no esta disponible para apostar");
        }

        return carrera;
    }

    private Carrera buscarCarreraPorNumero(int nroCarrera) {
        for (Jornada jornada : jornadas) {
            for (Carrera carrera : jornada.getCarreras()) {
                if (carrera.getNroCarrera() == nroCarrera) {
                    return carrera;
                }
            }
        }

        return null;
    }

    private Carrera obtenerCarreraExistente(int nroCarrera) throws ApuestaException {
        Carrera carrera = buscarCarreraPorNumero(nroCarrera);

        if (carrera == null) {
            throw new ApuestaException("No existe la carrera indicada");
        }

        return carrera;
    }

    private GestionarCarreraDto crearGestionarCarreraDto(Carrera carrera) {
        List<CaballoParticipante> participantes = new ArrayList<>(carrera.getParticipantes());
        ordenarCaballosPorNumeroAscendente(participantes);

        List<CaballoGestionDto> caballos = new ArrayList<>();
        for (CaballoParticipante participante : participantes) {
            caballos.add(new CaballoGestionDto(
                    participante.getNumeroSilleta(),
                    participante.getCaballo().getNombre(),
                    participante.getDividendoActual(),
                    carrera.calcularTotalApostadoCaballo(participante.getNumeroSilleta()),
                    carrera.contarApuestasCaballo(participante.getNumeroSilleta())));
        }

        return new GestionarCarreraDto(
                carrera.getNroCarrera(),
                carrera.getNombre(),
                carrera.getEstado(),
                carrera.getTotalApostado(),
                caballos);
    }

    private void pagarApuestasGanadoras(Carrera carrera, CaballoParticipante ganador) {
        for (Apuesta apuesta : carrera.getApuestas()) {
            boolean apuestaGanadora = apuesta.getNroRegistrodeCaballo() == ganador.getNumeroSilleta();
            boolean apuestaVigente = !"Descartada".equals(apuesta.obtenerEstado());

            if (apuestaGanadora && apuestaVigente) {
                ModalidadApuesta modalidad = obtenerModalidad(apuesta.getTipoApuesta());
                double montoPagado = modalidad.calcularPago(
                        apuesta.getMonto(),
                        ganador.getDividendoActual(),
                        carrera.calcularTotalApostadoCaballo(ganador.getNumeroSilleta()));
                apuesta.pagar(montoPagado);
            }
        }
    }

    private CaballoParticipante buscarParticipanteEnCarrera(Carrera carrera, int nroCaballo) {
        for (CaballoParticipante participante : carrera.getParticipantes()) {
            if (participante.getNumeroSilleta() == nroCaballo) {
                return participante;
            }
        }

        return null;
    }

    private ModalidadApuesta obtenerModalidad(String tipoApuesta) {
        for (ModalidadApuesta modalidad : modalidades) {
            if (modalidad.acepta(tipoApuesta)) {
                return modalidad;
            }
        }
        return modalidades.get(0);
    }

    private double calcularDividendoSimulado(Carrera carrera, int nroCaballo, double montoApostado) {
        double pozo = carrera.getTotalApostado() + montoApostado;
        double apostadoAlCaballo = carrera.calcularTotalApostadoCaballo(nroCaballo) + montoApostado;
        return Carrera.calcularDividendo(pozo, apostadoAlCaballo, PORCENTAJE_COMISION);
    }

    private void actualizarDividendos(Carrera carrera) {
        carrera.actualizarDividendos(PORCENTAJE_COMISION);
    }

    private TableroAdministradorDto armarTablero(Jornada jornada) {
        TableroAdministradorDto tablero = new TableroAdministradorDto();
        double totalApostado = jornada.getTotalApostado();
        double totalPagado = jornada.getTotalPagado();

        tablero.setFechaJornada(jornada.getFechaJornada());
        tablero.setTotalApostado(totalApostado);
        tablero.setTotalPagado(totalPagado);
        tablero.setComisiones(jornada.calcularComisiones(PORCENTAJE_COMISION));
        tablero.setBalanceGeneral(totalApostado - totalPagado);
        tablero.setCarrerasTotales(jornada.getCarreras().size());
        tablero.setCarrerasFinalizadas(jornada.contarCarrerasFinalizadas());
        tablero.setCarrerasFaltanCorrer(jornada.contarCarrerasFaltanCorrer());
        tablero.setCarrerasFinalizadasDetalle(obtenerCarrerasFinalizadas(jornada));
        tablero.setProximasCarreras(obtenerProximasCarreras(jornada));

        return tablero;
    }

    private Jornada obtenerJornadaActual() throws ApuestaException {
        LocalDate hoy = LocalDate.now();
        Jornada jornadaActual = null;

        for (Jornada jornada : jornadas) {
            if (!jornada.getFechaJornada().isAfter(hoy)) {
                if (jornadaActual == null || jornada.getFechaJornada().isAfter(jornadaActual.getFechaJornada())) {
                    jornadaActual = jornada;
                }
            }
        }

        if (jornadaActual == null) {
            throw new ApuestaException("No hay jornadas disponibles");
        }

        return jornadaActual;
    }

    private Jornada obtenerJornadaPorFecha(LocalDate fecha) throws ApuestaException {
        for (Jornada jornada : jornadas) {
            if (jornada.getFechaJornada().equals(fecha)) {
                return jornada;
            }
        }

        throw new ApuestaException("No existe una jornada para la fecha indicada");
    }

    private List<CarreraFinalizadaDto> obtenerCarrerasFinalizadas(Jornada jornada) {
        List<Carrera> carrerasFinalizadas = jornada.getCarrerasFinalizadas();

        ordenarCarrerasPorNumeroDescendente(carrerasFinalizadas);

        List<CarreraFinalizadaDto> carrerasDto = new ArrayList<>();
        for (Carrera carrera : carrerasFinalizadas) {
            carrerasDto.add(crearCarreraFinalizadaDto(carrera));
        }

        return carrerasDto;
    }

    private List<CarreraPendienteDto> obtenerProximasCarreras(Jornada jornada) {
        List<Carrera> proximasCarreras = jornada.getCarrerasNoFinalizadas();

        ordenarCarrerasPorNumeroAscendente(proximasCarreras);

        List<CarreraPendienteDto> carrerasDto = new ArrayList<>();
        for (Carrera carrera : proximasCarreras) {
            CarreraPendienteDto carreraDto = new CarreraPendienteDto(
                    carrera.getNroCarrera(),
                    carrera.getEstado(),
                    carrera.getCantidadCaballos(),
                    carrera.getTotalApostado(),
                    carrera.getCantidadApuestas());

            carrerasDto.add(carreraDto);
        }

        return carrerasDto;
    }

    private CarreraFinalizadaDto crearCarreraFinalizadaDto(Carrera carrera) {
        String horaFin = "";
        if (carrera.getHoraFin() != null) {
            horaFin = carrera.getHoraFin().format(DateTimeFormatter.ofPattern("HH:mm"));
        }

        CaballoParticipante ganador = obtenerGanador(carrera);
        String caballoGanador = "";

        if (ganador != null) {
            caballoGanador = ganador.getCaballo().getNombre();
        }

        return new CarreraFinalizadaDto(
                carrera.getNroCarrera(),
                horaFin,
                carrera.getCantidadCaballos(),
                carrera.getTotalApostado(),
                carrera.getTotalPagado(),
                caballoGanador,
                calcularDividendoFinal(carrera));
    }

    private double calcularDividendoFinal(Carrera carrera) {
        CaballoParticipante ganador = obtenerGanador(carrera);
        if (ganador == null) {
            return 0;
        }

        return carrera.calcularDividendoFinal(ganador, PORCENTAJE_COMISION);
    }

    private CaballoParticipante obtenerGanador(Carrera carrera) {
        for (CaballoParticipante participante : carrera.getParticipantes()) {
            if (participante.getPosicion() == 1) {
                return participante;
            }
        }

        return null;
    }

    private void ordenarCarrerasPorNumeroAscendente(List<Carrera> carreras) {
        for (int i = 0; i < carreras.size(); i++) {
            for (int j = i + 1; j < carreras.size(); j++) {
                Carrera carreraActual = carreras.get(i);
                Carrera carreraSiguiente = carreras.get(j);

                if (carreraActual.getNroCarrera() > carreraSiguiente.getNroCarrera()) {
                    carreras.set(i, carreraSiguiente);
                    carreras.set(j, carreraActual);
                }
            }
        }
    }

    private void ordenarCarrerasPorNumeroDescendente(List<Carrera> carreras) {
        for (int i = 0; i < carreras.size(); i++) {
            for (int j = i + 1; j < carreras.size(); j++) {
                Carrera carreraActual = carreras.get(i);
                Carrera carreraSiguiente = carreras.get(j);

                if (carreraActual.getNroCarrera() < carreraSiguiente.getNroCarrera()) {
                    carreras.set(i, carreraSiguiente);
                    carreras.set(j, carreraActual);
                }
            }
        }
    }

    private void ordenarCaballosPorNumeroAscendente(List<CaballoParticipante> caballos) {
        for (int i = 0; i < caballos.size(); i++) {
            for (int j = i + 1; j < caballos.size(); j++) {
                CaballoParticipante caballoActual = caballos.get(i);
                CaballoParticipante caballoSiguiente = caballos.get(j);

                if (caballoActual.getNumeroSilleta() > caballoSiguiente.getNumeroSilleta()) {
                    caballos.set(i, caballoSiguiente);
                    caballos.set(j, caballoActual);
                }
            }
        }
    }

    private void ordenarApuestasJugador(List<Apuesta> apuestas) {
        for (int i = 0; i < apuestas.size(); i++) {
            for (int j = i + 1; j < apuestas.size(); j++) {
                Apuesta apuestaActual = apuestas.get(i);
                Apuesta apuestaSiguiente = apuestas.get(j);

                if (apuestaDebeIrDespues(apuestaActual, apuestaSiguiente)) {
                    apuestas.set(i, apuestaSiguiente);
                    apuestas.set(j, apuestaActual);
                }
            }
        }
    }

    private boolean apuestaDebeIrDespues(Apuesta apuestaActual, Apuesta apuestaSiguiente) {
        LocalDate fechaActual = apuestaActual.getCarrera().getFechaCarrera();
        LocalDate fechaSiguiente = apuestaSiguiente.getCarrera().getFechaCarrera();

        if (fechaActual.isBefore(fechaSiguiente)) {
            return true;
        }

        if (fechaActual.equals(fechaSiguiente)) {
            int numeroActual = apuestaActual.getCarrera().getNroCarrera();
            int numeroSiguiente = apuestaSiguiente.getCarrera().getNroCarrera();
            return numeroActual < numeroSiguiente;
        }

        return false;
    }

}
