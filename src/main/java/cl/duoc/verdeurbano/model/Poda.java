package cl.duoc.verdeurbano.model;

import java.util.Locale;

/** Poda: visitas × plantas × $50 (baja) o $150 (alta). */
public final class Poda extends OrdenJardineria {
    public static final int TARIFA_BAJA = 50;
    public static final int TARIFA_ALTA = 150;
    private final int plantas;
    private final String altura;

    public Poda(String codigo, Solicitante solicitante, String descripcion,
                int visitas, int plantas, String altura) {
        super(codigo, solicitante, descripcion, visitas);
        if (plantas < 1 || plantas > 500) {
            throw new IllegalArgumentException("Las plantas deben estar entre 1 y 500.");
        }
        if (altura == null || !(altura.equalsIgnoreCase("BAJA") || altura.equalsIgnoreCase("ALTA"))) {
            throw new IllegalArgumentException("La altura debe ser BAJA o ALTA.");
        }
        this.plantas = plantas;
        this.altura = altura.toUpperCase(Locale.ROOT);
    }

    public int getPlantas() { return plantas; }
    public String getAltura() { return altura; }
    @Override public String getTipo() { return "PODA"; }
    @Override public String getDetalle() { return plantas + " plantas · altura " + altura.toLowerCase(Locale.ROOT); }

    @Override
    public double calcularValor() {
        int tarifa = "ALTA".equals(altura) ? TARIFA_ALTA : TARIFA_BAJA;
        return (double) getVisitas() * plantas * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return resumenBase()
                + "Plantas: " + plantas + " · Altura: " + altura + "\n"
                + String.format("Valor calculado: $%,.0f", calcularValor());
    }
}
