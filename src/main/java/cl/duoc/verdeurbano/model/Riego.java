package cl.duoc.verdeurbano.model;

import java.time.LocalDate;

public class Riego extends Solicitud {
    public Riego(String codigo, String cliente, String direccion,
                 LocalDate fecha, int m2, double vecesSemana) {
        super(codigo, cliente, direccion, fecha, m2, vecesSemana);
    }
    @Override public String getTipo() { return "RIEGO"; }
    @Override public double calcularValor() {
        return getCantidad() * 250 + getFactor() * 2000;
    }
}
