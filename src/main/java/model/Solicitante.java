package cl.duoc.verdeurbano.model;

public class Solicitante {
    private final String codigo, nombre, correo;

    public Solicitante(String codigo, String nombre, String correo) {
        this.codigo = codigo; this.nombre = nombre; this.correo = correo;
    }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
}
