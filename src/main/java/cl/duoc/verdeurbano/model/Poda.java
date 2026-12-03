package cl.duoc.verdeurbano.model;

import java.time.LocalDate;

public class Poda extends Solicitud {
    public Poda(String codigo, String cliente, String direccion,
                LocalDate fecha, int arboles, double altura) {
        super(codigo, cliente, direccion, fecha, arboles, altura);
    }
    @Override public String getTipo() { return "PODA"; }
    @Override public double calcularValor() {
        double base = getCantidad() * 12000;
        double recargo = getFactor() > 3 ? getCantidad() * 5000 : 0;
        return base + recargo;
    }
}
