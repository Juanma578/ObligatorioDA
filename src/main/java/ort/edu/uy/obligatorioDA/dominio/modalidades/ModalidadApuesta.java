package ort.edu.uy.obligatorioDA.dominio.modalidades;

public interface ModalidadApuesta {
    String getNombre();

    boolean acepta(String tipoApuesta);

    double calcularCosto(double monto);

    double calcularPago(double monto, double dividendo, double totalApostadoCaballo);
}
