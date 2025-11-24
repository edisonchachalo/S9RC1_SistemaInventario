package ejersistemainventario;

public class Inventario {
    protected String nombreModulo;

    public Inventario(String nombreModulo) {
        this.nombreModulo = nombreModulo;
    }

    public String getNombreModulo() { return nombreModulo; }
}