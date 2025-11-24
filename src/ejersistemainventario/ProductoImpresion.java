package ejersistemainventario;

public class ProductoImpresion extends Producto {
    public ProductoImpresion(String sku, String marca, int cantidad, double precioCompra) {
        super(sku, marca, cantidad, precioCompra, "Impresion");
    }
}