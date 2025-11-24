package ejersistemainventario;

public class Cliente extends Facturacion {
    private String nombre;
    private String cedula;
    private String telefono;
    private String correo;

    public Cliente(String nombre, String cedula, String telefono, String correo) {
        this.nombre = nombre;
        this.cedula = cedula;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String getNombre() { return nombre; }
    public String getCedula() { return cedula; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }

    @Override
    public String toString() {
        return String.format("Cliente: %s | Cédula: %s | Tel: %s | Email: %s",
                nombre, cedula, telefono, correo);
    }
}