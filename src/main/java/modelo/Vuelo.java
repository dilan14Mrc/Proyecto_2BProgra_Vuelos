package modelo;

public class Vuelo {
    private String codigo;
    private String origen;
    private String destino;
    private String fechaSalida;
    private String fechaLlegada;
    private double precio;
    private int asientos;
    private String avion;
    
    public Vuelo(String codigo, String origen, String destino, 
                 String fechaSalida, String fechaLlegada,
                 double precio, int asientos, String avion) {
        this.codigo = codigo;
        this.origen = origen;
        this.destino = destino;
        this.fechaSalida = fechaSalida;
        this.fechaLlegada = fechaLlegada;
        this.precio = precio;
        this.asientos = asientos;
        this.avion = avion;
    }
    
    // Getters simples
    public String getCodigo() { return codigo; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public double getPrecio() { return precio; }
    public int getAsientos() { return asientos; }
    
    public String toString() {
        return codigo + " - " + origen + " a " + destino + " - $" + precio;
    }
}