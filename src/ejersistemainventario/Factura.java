package ejersistemainventario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Factura extends Facturacion {
    private int numero;
    private LocalDate fecha;
    private Cliente cliente;
    private List<DetalleFactura> detalles;
    private static int contador = 0;
    public static final double IVA = 0.15;

    public Factura(Cliente cliente) {
        this.numero = ++contador;
        this.fecha = LocalDate.now();
        this.cliente = cliente;
        this.detalles = new ArrayList<>();
    }

    public int getNumero() { return numero; }
    public LocalDate getFecha() { return fecha; }
    public Cliente getCliente() { return cliente; }
    public List<DetalleFactura> getDetalles() { return detalles; }

    public void agregarDetalle(DetalleFactura d) { detalles.add(d); }

    public double subtotal() {
        return detalles.stream().mapToDouble(DetalleFactura::subtotal).sum();
    }

    public double total() {
        return subtotal() * (1 + IVA);
    }

    public boolean dentroGarantia() {
        return LocalDate.now().isBefore(fecha.plusYears(1)) || LocalDate.now().isEqual(fecha.plusYears(1));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Factura N°: %d | Fecha: %s\n", numero, fecha));
        sb.append(cliente).append("\n");
        for (DetalleFactura d : detalles) {
            sb.append("  - ").append(d).append("\n");
        }
        sb.append(String.format("Subtotal: %.2f | IVA(15%%): %.2f | Total: %.2f\n",
                subtotal(), subtotal() * IVA, total()));
        return sb.toString();
    }

    public static int getFacturas() { return contador; }
}