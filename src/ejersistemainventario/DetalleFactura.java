package ejersistemainventario;

import java.util.List;

public class DetalleFactura extends Facturacion {
    private Producto producto;
    private int cantidad;
    private double precioVentaUnitario;
    private List<String> series;

    public DetalleFactura(Producto producto, int cantidad, double precioVentaUnitario, List<String> series) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioVentaUnitario = precioVentaUnitario;
        this.series = series;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double getPrecioVentaUnitario() { return precioVentaUnitario; }
    public List<String> getSeries() { return series; }

    public double subtotal() { return cantidad * precioVentaUnitario; }

    @Override
    public String toString() {
        return String.format("SKU: %s | Cant: %d | P.Unit: %.2f | Subtotal: %.2f | Series: %s",
                producto.getSku(), cantidad, precioVentaUnitario, subtotal(), String.join(",", series));
    }
}