package ejersistemainventario;

public class ProductoComputo extends Producto {
    public ProductoComputo(String sku, String marca, int cantidad, double precioCompra) {
        super(sku, marca, cantidad, precioCompra, "Computo");
    }
}