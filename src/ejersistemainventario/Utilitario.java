package ejersistemainventario;

import java.util.ArrayList;
import java.util.List;

public class Utilitario {
    private List<Producto> productos = new ArrayList<>();
    private List<Cliente> clientes = new ArrayList<>();
    private List<Factura> facturas = new ArrayList<>();

    public static final double GANANCIA = 0.20;      // 20% sobre precio de compra máximo
    private static final int LIMITE_TIPO = 10;       // capacidad máxima por módulo (Computo/Impresion/Redes)
    private static final double PRESUPUESTO = 20000; // por módulo

    // Gasto acumulado por módulo
    private java.util.Map<String, Double> gastoCategoria = new java.util.HashMap<>();

    public Utilitario() {
        gastoCategoria.put("Computo", 0.0);
        gastoCategoria.put("Impresion", 0.0);
        gastoCategoria.put("Redes", 0.0);
    }

    // ===== Clientes =====
    public Cliente registrarCliente(String nombre, String cedula, String telefono, String correo) {
        Cliente existente = buscarCliente(cedula);
        if (existente != null) return existente;
        Cliente c = new Cliente(nombre, cedula, telefono, correo);
        clientes.add(c);
        return c;
    }

    public Cliente buscarCliente(String cedula) {
        return clientes.stream().filter(c -> c.getCedula().equals(cedula)).findFirst().orElse(null);
    }

    // ===== Inventario =====
    public boolean agregarProducto(Producto p) {
        double costoCompra = p.getCantidad() * p.getPrecioCompraMax();
        double gastoActual = gastoCategoria.get(p.getNombreModulo());
        if (gastoActual + costoCompra > PRESUPUESTO) {
            System.out.println("No hay fondos suficientes para realizar la compra.");
            return false;
        }
        int stockTipo = productos.stream()
                .filter(prod -> prod.getNombreModulo().equals(p.getNombreModulo()))
                .mapToInt(Producto::getCantidad)
                .sum();

        if (stockTipo + p.getCantidad() > LIMITE_TIPO) {
            System.out.println("No se puede agregar más productos: límite de bodega alcanzado.");
            return false;
        }

        // Si el SKU existe, reabastece sobre ese producto (manteniendo política de precio máximo)
        Producto existente = buscarProductoPorSku(p.getSku());
        if (existente != null) {
            existente.aumentarStock(p.getCantidad(), p.getPrecioCompraMax());
        } else {
            productos.add(p);
        }

        gastoCategoria.put(p.getNombreModulo(), gastoActual + costoCompra);
        System.out.println("Producto agregado/reabastecido correctamente.");
        return true;
    }

    public Producto buscarProductoPorSku(String sku) {
        return productos.stream().filter(p -> p.getSku().equals(sku)).findFirst().orElse(null);
    }

    public java.util.List<Producto> listarInventario() { return productos; }

    public java.util.List<Producto> listarDisponiblesVenta() {
        java.util.List<Producto> disponibles = new java.util.ArrayList<>();
        for (Producto p : productos) {
            if (!p.agotado()) disponibles.add(p);
        }
        return disponibles;
    }

    public double calcularPrecioVentaUnitario(Producto p) {
        return p.getPrecioCompraMax() * (1 + GANANCIA);
    }

    // ===== Facturación =====
    public Factura emitirFactura(Cliente cliente, java.util.List<DetalleFactura> detalles) {
        if (cliente == null || cliente.getCedula() == null || cliente.getCorreo() == null) {
            throw new IllegalArgumentException("Factura inválida: cliente incompleto.");
        }

        Factura f = new Factura(cliente);

        for (DetalleFactura d : detalles) {
            Producto p = d.getProducto();
            int cantidad = d.getCantidad();

            if (p.getCantidad() < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente para SKU " + p.getSku());
            }
            p.disminuirStock(cantidad);
            f.agregarDetalle(d);

            // Alertas
            if (p.agotado()) {
                System.out.printf("ALERTA: Producto %s agotado.\n", p.getSku());
            } else if (p.enMinimo()) {
                System.out.printf("ALERTA: Producto %s en nivel mínimo (%d).\n", p.getSku(), p.getCantidad());
            }
        }

        facturas.add(f);
        return f;
    }

    public Factura buscarFacturaPorNumero(int numero) {
        return facturas.stream().filter(f -> f.getNumero() == numero).findFirst().orElse(null);
    }

    public java.util.List<Factura> buscarFacturasPorCedula(String cedula) {
        java.util.List<Factura> lista = new java.util.ArrayList<>();
        for (Factura f : facturas) {
            if (f.getCliente().getCedula().equals(cedula)) {
                lista.add(f);
            }
        }
        return lista;
    }

    // ===== Reportes =====
    public void imprimirInventarioTabla() {
        System.out.printf("%-12s %-12s %-12s %-10s %-12s\n", "SKU", "Marca", "Modulo", "Cant", "PrecioMax");
        for (Producto p : productos) {
            System.out.printf("%-12s %-12s %-12s %-10d %-12.2f\n",
                    p.getSku(), p.getMarca(), p.getNombreModulo(), p.getCantidad(), p.getPrecioCompraMax());
        }
        for (Producto p : productos) {
            if (p.agotado()) System.out.printf("ALERTA: %s agotado.\n", p.getSku());
            else if (p.enMinimo()) System.out.printf("ALERTA: %s en nivel mínimo (%d).\n", p.getSku(), p.getCantidad());
        }
    }

    public void imprimirFactura(Factura f) {
        System.out.println(f);
        System.out.println("Garantía: " + (f.dentroGarantia() ? "Vigente" : "Vencida"));
    }

    // ===== Menús =====
    public void menuPrincipal() {
        System.out.println("\n=== INVENTARIO UDLA ===");
        System.out.println("1. Agregar inventario");
        System.out.println("2. Facturación");
        System.out.println("3. Reabastecer producto");
        System.out.println("4. Mostrar Stock de Inventario");
        System.out.println("5. Garantía");
        System.out.println("6. Salir");
        System.out.print("Seleccione una opción: ");
    }

    public void menuAgregarInventario() {
        System.out.println("\n=== Agregar inventario ===");
        System.out.println("1. Agregar equipos de computo");
        System.out.println("2. Agregar equipos de impresión");
        System.out.println("3. Agregar equipos de redes");
        System.out.print("Seleccione categoría: ");
    }

    // Submenú por categoría
    public void menuTiposPorCategoria(int categoria) {
        switch (categoria) {
            case 1:
                System.out.println("\nSeleccione el equipo de cómputo a agregar");
                System.out.println("1. Laptop");
                System.out.println("2. AIO");
                System.out.println("3. Escritorio");
                System.out.print("Tipo: ");
                break;
            case 2:
                System.out.println("\nSeleccione el equipo de impresión a agregar");
                System.out.println("1. Impresora Inyección");
                System.out.println("2. Impresora Láser");
                System.out.println("3. Impresora Matricial");
                System.out.print("Tipo: ");
                break;
            case 3:
                System.out.println("\nSeleccione el equipo de redes a agregar");
                System.out.println("1. Router");
                System.out.println("2. Switch");
                System.out.println("3. Firewall");
                System.out.print("Tipo: ");
                break;
            default:
                System.out.println("Categoría inválida.");
        }
    }

    // Crear producto según categoría y tipo
    public Producto crearProductoPorCategoriaYTipo(int categoria, int tipo, String sku, String marca, int cantidad, double precioCompra) {
        switch (categoria) {
            case 1: // Computo
                switch (tipo) {
                    case 1: return new ProductoComputo(sku, marca, cantidad, precioCompra);   // Laptop
                    case 2: return new ProductoComputo(sku, marca, cantidad, precioCompra);   // AIO
                    case 3: return new ProductoComputo(sku, marca, cantidad, precioCompra);   // Escritorio
                    default: return null;
                }
            case 2: // Impresión
                switch (tipo) {
                    case 1: return new ProductoImpresion(sku, marca, cantidad, precioCompra); // Inyección
                    case 2: return new ProductoImpresion(sku, marca, cantidad, precioCompra); // Láser
                    case 3: return new ProductoImpresion(sku, marca, cantidad, precioCompra); // Matricial
                    default: return null;
                }
            case 3: // Redes
                switch (tipo) {
                    case 1: return new ProductoRed(sku, marca, cantidad, precioCompra);       // Router
                    case 2: return new ProductoRed(sku, marca, cantidad, precioCompra);       // Switch
                    case 3: return new ProductoRed(sku, marca, cantidad, precioCompra);       // Firewall
                    default: return null;
                }
            default:
                return null;
        }
    }
}
