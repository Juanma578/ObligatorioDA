package ort.edu.uy.obligatorioDA.dominio.modalidades;

public class Super extends ModalidadBase {
    private static final double COSTO = 2;
    private static final double DIVIDENDO_MINIMO_FACTOR_BAJO = 2;

    public Super() {
        super("Super");
    }

    @Override
    public boolean acepta(String tipoApuesta) {
        if (tipoApuesta == null) {
            return false;
        }

        String tipo = tipoApuesta.trim().toLowerCase();
        return "super".equals(tipo);
    }

    @Override
    public double calcularCosto(double monto) {
        return monto * COSTO;
    }

    @Override
    public double calcularPago(double monto, double dividendo, double totalApostadoCaballo) {
        double factor = dividendo >= DIVIDENDO_MINIMO_FACTOR_BAJO ? 3 : 4;
        return monto * dividendo * factor;
    }
}
