package ejersistemainventario;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainInventario {
    public static void main(String[] args) {
        Utilitario u = new Utilitario();
        Scanner sc = new Scanner(System.in);
        int opc;

        do {
            u.menuPrincipal();
            try {
                opc = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                opc = -1;
            }

            switch (opc) {
                case 1: { // Agregar inventario inicial
                    u.menuAgregarInventario();
                    int cat = Integer.parseInt(sc.nextLine());
                    if (cat < 1 || cat > 3) { System.out.println("Categoría inválida."); break; }

                    u.menuTiposPorCategoria(cat);
                    int tipo = Integer.parseInt(sc.nextLine());

                    System.out.print("SKU: ");
                    String sku = sc.nextLine();
                    System.out.print("Marca: ");
                    String marca = sc.nextLine();
                    System.out.print("Cantidad: ");
                    int cantidad = Integer.parseInt(sc.nextLine());
                    System.out.print("Precio compra unitario: ");
                    double precio = Double.parseDouble(sc.nextLine());

                    Producto p = u.crearProductoPorCategoriaYTipo(cat, tipo, sku, marca, cantidad, precio);
                    if (p == null) {
                        System.out.println("Tipo inválido.");
                    } else {
                        u.agregarProducto(p);
                    }
                } break;

                case 2: { // Facturación
                    if (u.listarInventario().isEmpty()) {
                        System.out.println("No se puede facturar: no hay productos en el inventario.");
                        break;
                    }

                    System.out.print("Cédula del cliente: ");
                    String cedula = sc.nextLine();
                    Cliente cliente = u.buscarCliente(cedula);

                    if (cliente != null) {
                        System.out.println("Cliente encontrado:");
                        System.out.println(cliente);
                    } else {
                        System.out.println("Cliente no registrado. Ingrese los datos:");
                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine();
                        System.out.print("Teléfono: ");
                        String tel = sc.nextLine();
                        System.out.print("Correo: ");
                        String correo = sc.nextLine();
                        cliente = u.registrarCliente(nombre, cedula, tel, correo);
                    }

                    List<DetalleFactura> detalles = new ArrayList<>();
                    boolean agregarMas = true;

                    do {
                        System.out.println("\nProductos disponibles para venta:");
                        System.out.printf("%-12s %-12s %-12s %-10s %-12s\n", "SKU", "Marca", "Modulo", "Cant", "PrecioVenta");
                        for (Producto p : u.listarDisponiblesVenta()) {
                            double pv = u.calcularPrecioVentaUnitario(p);
                            System.out.printf("%-12s %-12s %-12s %-10d %-12.2f\n",
                                    p.getSku(), p.getMarca(), p.getNombreModulo(), p.getCantidad(), pv);
                        }

                        System.out.print("Ingrese SKU a vender: ");
                        String sku = sc.nextLine();
                        Producto p = u.buscarProductoPorSku(sku);
                        if (p == null || p.agotado()) {
                            System.out.println("SKU no disponible.");
                        } else {
                            System.out.print("Cantidad a vender: ");
                            int cant = Integer.parseInt(sc.nextLine());
                            if (cant <= 0 || cant > p.getCantidad()) {
                                System.out.println("Cantidad inválida o supera stock.");
                            } else {
                                List<String> series = new ArrayList<>();
                                for (int i = 1; i <= cant; i++) {
                                    System.out.print("Serie " + i + ": ");
                                    series.add(sc.nextLine());
                                }
                                double precioVentaUnitario = u.calcularPrecioVentaUnitario(p);
                                DetalleFactura d = new DetalleFactura(p, cant, precioVentaUnitario, series);
                                detalles.add(d);
                            }
                        }

                        System.out.print("¿Agregar más productos? (1=Sí, 2=No): ");
                        agregarMas = "1".equals(sc.nextLine()); // Actualización
                    } while (agregarMas);

                    Factura f = u.emitirFactura(cliente, detalles);
                    u.imprimirFactura(f);
                } break;

                case 3: { // Reabastecer
                    u.menuAgregarInventario();
                    int cat = Integer.parseInt(sc.nextLine());
                    if (cat < 1 || cat > 3) { System.out.println("Categoría inválida."); break; }

                    u.menuTiposPorCategoria(cat);
                    int tipo = Integer.parseInt(sc.nextLine());

                    System.out.print("SKU: ");
                    String sku = sc.nextLine();
                    System.out.print("Marca: ");
                    String marca = sc.nextLine();
                    System.out.print("Cantidad: ");
                    int cantidad = Integer.parseInt(sc.nextLine());
                    System.out.print("Precio compra unitario: ");
                    double precio = Double.parseDouble(sc.nextLine());

                    Producto p = u.crearProductoPorCategoriaYTipo(cat, tipo, sku, marca, cantidad, precio);
                    if (p == null) {
                        System.out.println("Tipo inválido.");
                    } else {
                        u.agregarProducto(p); // reutiliza validación de presupuesto y límite
                    }
                } break;

                case 4: { // Mostrar stock
                    System.out.println("\n=== INVENTARIO DISPONIBLE ===");
                    u.imprimirInventarioTabla();
                } break;

                case 5: { // Garantía
                    System.out.println("\n=== Garantía ===");
                    System.out.println("1. Buscar por factura");
                    System.out.println("2. Buscar por cédula");
                    System.out.print("Seleccione opción: ");
                    String sub = sc.nextLine();

                    if ("1".equals(sub)) {
                        System.out.print("Número de factura: ");
                        int num = Integer.parseInt(sc.nextLine());
                        Factura f = u.buscarFacturaPorNumero(num);
                        if (f == null) {
                            System.out.println("Factura no encontrada.");
                        } else {
                            u.imprimirFactura(f);
                        }
                    } else if ("2".equals(sub)) {
                        System.out.print("Cédula: ");
                        String ced = sc.nextLine();
                        List<Factura> lista = u.buscarFacturasPorCedula(ced);
                        if (lista.isEmpty()) {
                            System.out.println("No existen facturas para el cliente.");
                        } else {
                            for (Factura f : lista) {
                                u.imprimirFactura(f);
                            }
                        }
                    } else {
                        System.out.println("Opción no válida.");
                    }
                } break;

                case 6: {
                    System.out.println("Gracias por usar el sistema. Los datos no se persisten tras salir.");
                } break;

                default:
                    System.out.println("Opción no válida.");
            }

        } while (opc != 6);
    }
}
