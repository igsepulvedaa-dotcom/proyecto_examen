package cl.duoc.verdeurbano.model;

import java.util.Objects;

/** Clase padre abstracta: características comunes de Poda y Riego. */
public abstract class OrdenJardineria implements Resumible {
    public static final String PENDIENTE = "PENDIENTE";
    public static final String EN_PROCESO = "EN PROCESO";
    public static final String FINALIZADA = "FINALIZADA";

    private final String codigo;       // No se permite editar después del registro.
    private final Solicitante solicitante;
    private final String descripcion;
    private final int visitas;
    private String estado = PENDIENTE;

    protected OrdenJardineria(String codigo, Solicitante solicitante, String descripcion, int visitas) {
        if (codigo == null || !codigo.matches("JAR-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato JAR-0001.");
        }
        Objects.requireNonNull(solicitante, "El solicitante es obligatorio.");
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        if (visitas < 1 || visitas > 100) {
            throw new IllegalArgumentException("Las visitas deben estar entre 1 y 100.");
        }
        this.codigo = codigo;
        this.solicitante = solicitante;
        this.descripcion = descripcion.strip();
        this.visitas = visitas;
    }

    public abstract String getTipo();
    public abstract String getDetalle();
    public abstract double calcularValor();

    public String getCodigo() { return codigo; }
    public Solicitante getSolicitante() { return solicitante; }
    public String getDescripcion() { return descripcion; }
    public int getVisitas() { return visitas; }
    public String getEstado() { return estado; }

    public void setEstado(String nuevoEstado) {
        if (!PENDIENTE.equals(nuevoEstado)
                && !EN_PROCESO.equals(nuevoEstado)
                && !FINALIZADA.equals(nuevoEstado)) {
            throw new IllegalArgumentException("El estado debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = nuevoEstado;
    }

    protected String resumenBase() {
        return "Solicitud " + codigo + " (" + getTipo() + ")\n"
             + "Solicitante: " + solicitante.getNombre() + " [" + solicitante.getCodigo() + "]\n"
             + "Correo: " + solicitante.getCorreo() + "\n"
             + "Descripción: " + descripcion + "\n"
             + "Visitas: " + visitas + "\n"
             + "Estado: " + estado + "\n";
    }
}
