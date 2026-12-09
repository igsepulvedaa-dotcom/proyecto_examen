package cl.duoc.verdeurbano.model;

/** Riego: visitas × (tarifa del sistema + recargo por sector). */
public final class Riego extends OrdenJardineria {
    public static final int TARIFA_GOTEO = 2000;
    public static final int TARIFA_ASPERSION = 3500;
    public static final int RECARGO_EXTERIOR = 500;

    private final String sistema; // Goteo / Aspersión
    private final String sector;  // Interior / Exterior

    public Riego(String codigo, Solicitante solicitante, String descripcion,
                 int visitas, String sistema, String sector) {
        super(codigo, solicitante, descripcion, visitas);
        if (sistema == null || (!sistema.equalsIgnoreCase("Goteo")
                && !sistema.equalsIgnoreCase("Aspersión"))) {
            throw new IllegalArgumentException("El sistema debe ser Goteo o Aspersión.");
        }
        if (sector == null || (!sector.equalsIgnoreCase("Interior")
                && !sector.equalsIgnoreCase("Exterior"))) {
            throw new IllegalArgumentException("El sector debe ser Interior o Exterior.");
        }
        this.sistema = sistema.equalsIgnoreCase("Goteo") ? "Goteo" : "Aspersión";
        this.sector = sector.equalsIgnoreCase("Interior") ? "Interior" : "Exterior";
    }

    public String getSistema() { return sistema; }
    public String getSector() { return sector; }
    @Override public String getTipo() { return "RIEGO"; }
    @Override public String getDetalle() { return sistema + " · " + sector; }

    @Override
    public double calcularValor() {
        int tarifa = "Goteo".equals(sistema) ? TARIFA_GOTEO : TARIFA_ASPERSION;
        int recargo = "Exterior".equals(sector) ? RECARGO_EXTERIOR : 0;
        return (double) getVisitas() * (tarifa + recargo);
    }

    @Override
    public String obtenerResumen() {
        return resumenBase()
                + "Sistema: " + sistema + " · Sector: " + sector + "\n"
                + String.format("Valor calculado: $%,.0f", calcularValor());
    }
}
