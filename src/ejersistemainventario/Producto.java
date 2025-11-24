package ejersistemainventario;

public class Producto extends Inventario {
    private String sku;
    private String marca;
    private int cantidad;
    private double precioCompraMax;
    public static final int STOCK_MINIMO = 2;

    public Producto(String sku, String marca, int cantidad, double precioCompra, String nombreModulo) {
        super(nombreModulo);
        this.sku = sku;
        this.marca = marca;
        this.cantidad = cantidad;
        this.precioCompraMax = precioCompra;
    }

    public String getSku() { return sku; }
    public String getMarca() { return marca; }
    public int getCantidad() { return cantidad; }
    public double getPrecioCompraMax() { return precioCompraMax; }

    public void aumentarStock(int delta, double nuevoPrecioCompra) {
        if (delta > 0) {
            this.cantidad += delta;
            if (nuevoPrecioCompra > this.precioCompraMax) {
                this.precioCompraMax = nuevoPrecioCompra;
            }
        }
    }

    public boolean disminuirStock(int delta) {
        if (delta > 0 && delta <= cantidad) {
            cantidad -= delta;
            return true;
        }
        return false;
    }

    public boolean agotado() { return cantidad == 0; }
    public boolean enMinimo() { return cantidad <= STOCK_MINIMO; }

    @Override
    public String toString() {
        return String.format("%-10s %-10s %-10s %-10d %-10.2f",
                sku, marca, nombreModulo, cantidad, precioCompraMax);
    }
}