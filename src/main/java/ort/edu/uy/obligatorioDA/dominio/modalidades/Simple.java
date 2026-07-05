package ort.edu.uy.obligatorioDA.dominio.modalidades;

public class Simple extends ModalidadBase {

    public Simple() {
        super("Simple");
    }

    @Override
    public boolean acepta(String tipoApuesta) {
        return tipoApuesta == null || tipoApuesta.isBlank()
                || "simple".equals(tipoApuesta.trim().toLowerCase());
    }

    @Override
    public double calcularCosto(double monto) {
        return monto;
    }

    @Override
    public double calcularPago(double monto, double dividendo, double totalApostadoCaballo) {
        return monto * dividendo;
    }
}
