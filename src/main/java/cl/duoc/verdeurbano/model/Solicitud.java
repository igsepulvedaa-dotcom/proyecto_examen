package cl.duoc.verdeurbano.model;

import java.time.LocalDate;

public abstract class Solicitud {
    private String codigo, cliente, direccion, estado = "PENDIENTE";
    private LocalDate fecha;
    private int cantidad;
    private double factor;

    protected Solicitud(String codigo, String cliente, String direccion,
                        LocalDate fecha, int cantidad, double factor) {
        this.codigo = codigo; this.cliente = cliente; this.direccion = direccion;
        this.fecha = fecha; this.cantidad = cantidad; this.factor = factor;
    }

    public abstract String getTipo();
    public abstract double calcularValor();

    public String getCodigo() { return codigo; }
    public String getCliente() { return cliente; }
    public String getDireccion() { return direccion; }
    public LocalDate getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getCantidad() { return cantidad; }
    public double getFactor() { return factor; }
}
