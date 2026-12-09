package cl.duoc.verdeurbano;

import cl.duoc.verdeurbano.model.*;

/** Pruebas del modelo sin necesitar una base de datos. */
public class PruebaModelo {
    public static void main(String[] args) {
        Solicitante sol = new Solicitante("ENT-0001", "Persona Ejemplo", "persona@ejemplo.cl");
        OrdenJardineria poda = new Poda("JAR-0001", sol, "Poda", 2, 10, "ALTA");
        OrdenJardineria riego = new Riego("JAR-0002", sol, "Riego", 3, "Aspersión", "Exterior");
        comprobar(poda.calcularValor() == 3000, "Poda debe dar 3000");
        comprobar(riego.calcularValor() == 12000, "Riego debe dar 12000");
        comprobar(poda.getEstado().equals(OrdenJardineria.PENDIENTE), "Estado inicial Pendiente");
        comprobar(poda.obtenerResumen().contains("$3,000") || poda.obtenerResumen().contains("$3.000"),
                "Resumen de poda debe tener precio");
        rechaza(() -> new Poda("JAR-0003", sol, "Poda", 1, 501, "BAJA"));
        rechaza(() -> new Poda("JAR-0003", sol, "Poda", 101, 10, "BAJA"));
        rechaza(() -> new Riego("JAR-0004", sol, "Riego", 1, "Manual", "Interior"));
        rechaza(() -> new Solicitante("SOL-001", "Ficticio", "f@ejemplo.cl"));
        System.out.println("OK: cálculos, estados y validaciones del modelo aprobados.");
    }
    private static void comprobar(boolean correcto, String detalle) {
        if (!correcto) throw new AssertionError(detalle);
    }
    private static void rechaza(Runnable prueba) {
        try { prueba.run(); throw new AssertionError("Debió rechazar datos inválidos"); }
        catch (IllegalArgumentException esperado) { /* correcto */ }
    }
}
