package ort.edu.uy.obligatorioDA.dominio.modalidades;

public class Triple extends ModalidadBase {
    private static final double COSTO = 1.5;
    private static final double MINIMO_APOSTADO_FACTOR_ALTO = 100000;

    public Triple() {
        super("Triple");
    }

    @Override
    public boolean acepta(String tipoApuesta) {
        if (tipoApuesta == null) {
            return false;
        }

        String tipo = tipoApuesta.trim().toLowerCase();
        return "triple".equals(tipo) || "multiple".equals(tipo);
    }

    @Override
    public double calcularCosto(double monto) {
        return monto * COSTO;
    }

    @Override
    public double calcularPago(double monto, double dividendo, double totalApostadoCaballo) {
        double factor = totalApostadoCaballo < MINIMO_APOSTADO_FACTOR_ALTO ? 2 : 3;
        return monto * dividendo * factor;
    }
}
