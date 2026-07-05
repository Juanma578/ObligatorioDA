package ort.edu.uy.obligatorioDA.dominio;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import ort.edu.uy.obligatorioDA.excepciones.ApuestaException;

public class Jugador extends Usuario {

    @Getter
    private double saldo;

    @Getter
    private List<Apuesta> historialApuestas;

    public Jugador(String nombreUsuario, String contrasenia, String nombre, double saldo) {
        super(nombreUsuario, contrasenia, nombre);
        this.saldo = saldo;
        this.historialApuestas = new ArrayList<>();
    }

    public Jugador(String nombreUsuario, String contrasenia, String nombre, double saldo, List<Apuesta> historialApuestas) {
        super(nombreUsuario, contrasenia, nombre);
        this.saldo = saldo;
        this.historialApuestas = historialApuestas;
    }

    public void debitarSaldo(double monto) throws ApuestaException {
        if (monto <= 0) {
            throw new ApuestaException("El monto debe ser mayor a cero");
        }

        if (saldo < monto) {
            throw new ApuestaException("Saldo insuficiente");
        }

        saldo -= monto;
    }

    public void acreditarSaldo(double monto) {
        if (monto > 0) {
            saldo += monto;
        }
    }

    public void agregarApuesta(Apuesta apuesta) {
        historialApuestas.add(apuesta);
    }

    public double getTotalApostado() {
        double total = 0;

        for (Apuesta apuesta : historialApuestas) {
            if (!"Descartada".equals(apuesta.obtenerEstado())) {
                total += apuesta.getMonto();
            }
        }

        return total;
    }

    public double getTotalGanado() {
        double total = 0;

        for (Apuesta apuesta : historialApuestas) {
            total += apuesta.getMontoPagado();
        }

        return total;
    }

    public String getIniciales() {
        if (getNombre() == null || getNombre().isBlank()) {
            return "";
        }

        StringBuilder iniciales = new StringBuilder();
        for (String parte : getNombre().trim().split("\\s+")) {
            if (!parte.isBlank()) {
                iniciales.append(Character.toUpperCase(parte.charAt(0)));
            }
            if (iniciales.length() == 2) {
                break;
            }
        }
        return iniciales.toString();
    }
}
