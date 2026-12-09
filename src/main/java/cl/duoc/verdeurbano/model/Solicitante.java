package cl.duoc.verdeurbano.model;

import java.util.Objects;

/** Una persona o entidad ficticia que solicita servicios de jardinería. */
public final class Solicitante {
    private final String codigo;
    private final String nombre;
    private final String correo;

    public Solicitante(String codigo, String nombre, String correo) {
        if (codigo == null || !codigo.matches("ENT-\\d{4}")) {
            throw new IllegalArgumentException("El código del solicitante debe ser ENT-0001.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del solicitante es obligatorio.");
        }
        if (correo == null || !correo.strip().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("El correo del solicitante debe ser válido.");
        }
        this.codigo = codigo;
        this.nombre = nombre.strip();
        this.correo = correo.strip();
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }

    @Override
    public String toString() { return codigo + " · " + nombre; }

    @Override
    public boolean equals(Object other) {
        return other instanceof Solicitante s && codigo.equals(s.codigo);
    }

    @Override
    public int hashCode() { return Objects.hash(codigo); }
}
