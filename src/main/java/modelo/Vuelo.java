package modelo;
public class Vuelo {
    private String codigo;
    private String origen;
    private String destino;
    private String fechaSalida;
    private String fechaLlegada;
    private double precio;
    private int asientosDisponibles;
    private String avion;
    
    public Vuelo(String codigo, String origen, String destino, String fechaSalida,
                 String fechaLlegada, double precio, int asientosDisponibles, String avion) {
        this.codigo = codigo;
        this.origen = origen;
        this.destino = destino;
        this.fechaSalida = fechaSalida;
        this.fechaLlegada = fechaLlegada;
        this.precio = precio;
        this.asientosDisponibles = asientosDisponibles;
        this.avion = avion;
    }
    
    // Getters
    public String getCodigo() { return codigo; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public String getFechaSalida() { return fechaSalida; }
    public String getFechaLlegada() { return fechaLlegada; }
    public double getPrecio() { return precio; }
    public int getAsientosDisponibles() { return asientosDisponibles; }
    public String getAvion() { return avion; }
    
    // Setters
    public void setAsientosDisponibles(int asientos) { 
        this.asientosDisponibles = asientos; 
    }
    
    // Método para tabla
    public Object[] toArray() {
        return new Object[]{
            codigo, 
            origen, 
            destino, 
            fechaSalida, 
            fechaLlegada, 
            String.format("$%.2f", precio), 
            String.valueOf(asientosDisponibles),
            avion
        };
    }
}