package ort.edu.uy.obligatorioDA.dominio;

import lombok.Getter;
import lombok.Setter;
import ort.edu.uy.obligatorioDA.utils.Observable;

@Getter
@Setter
public class Apuesta extends Observable {
    private double monto;
    private int nroRegistrodeCaballo;
    private Jugador jugador;
    private String estado;
    private Carrera carrera;
    private double montoPagado;
    private String tipoApuesta;
    
    public Apuesta(double monto, int nroRegistrodeCaballo, Jugador jugador) {
        this(monto, nroRegistrodeCaballo, jugador, null, "Simple");
    }

    public Apuesta(double monto, int nroRegistrodeCaballo, Jugador jugador, String tipoApuesta) {
        this(monto, nroRegistrodeCaballo, jugador, null, tipoApuesta);
    }

    public Apuesta(double monto, int nroRegistrodeCaballo, Jugador jugador, Carrera carrera) {
        this(monto, nroRegistrodeCaballo, jugador, carrera, "Simple");
    }

    public Apuesta(double monto, int nroRegistrodeCaballo, Jugador jugador, Carrera carrera, String tipoApuesta) {
        this.monto = monto;
        this.nroRegistrodeCaballo = nroRegistrodeCaballo;
        this.jugador = jugador;
        this.estado = "Confirmada";
        this.montoPagado = 0;
        this.carrera = carrera;
        this.tipoApuesta = tipoApuesta;
    }
    
    public void cambiarADescartada() {
        this.estado = "Descartada";
        avisar(this);
    }
    
    public void cambiarAConfirmada() {
        this.estado = "Confirmada";
        avisar(this);
    }
    
    public String obtenerEstado() {
        return this.estado;
    }

    public double calcularDividendoCobrado() {
        if (monto == 0) {
            return 0;
        }
        return montoPagado / monto;
    }

    public String obtenerEstadoParaJugador() {
        if (carrera != null && carrera.estaFinalizada()) {
            return "FINALIZADA";
        }
        return "POR CORRER";
    }

    public void pagar(double montoPagado) {
        this.montoPagado = montoPagado;
        if (jugador != null) {
            jugador.acreditarSaldo(montoPagado);
        }
        avisar(this);
    }
}
