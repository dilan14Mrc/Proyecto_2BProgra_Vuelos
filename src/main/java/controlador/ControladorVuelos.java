package controlador;

import modelo.*;
import java.util.*;

public class ControladorVuelos {
    private List<Vuelo> vuelos;
    
    public ControladorVuelos() {
        this.vuelos = cargarVuelos();
    }
    
    private List<Vuelo> cargarVuelos() {
        List<Vuelo> listaVuelos = new ArrayList<>();
        List<String[]> datos = GestorArchivos.leerVuelos();
        
        for (String[] fila : datos) {
            if (fila.length >= 8) {
                try {
                    Vuelo vuelo = new Vuelo(
                        fila[0].trim(),          // codigo
                        fila[1].trim(),          // origen
                        fila[2].trim(),          // destino
                        fila[3].trim(),          // fecha_salida
                        fila[4].trim(),          // fecha_llegada
                        Double.parseDouble(fila[5].trim()),  // precio
                        Integer.parseInt(fila[6].trim()),    // asientos_disponibles
                        fila[7].trim()           // avion
                    );
                    listaVuelos.add(vuelo);
                } catch (Exception e) {
                    System.out.println("Error en fila: " + Arrays.toString(fila));
                }
            }
        }
        
        return listaVuelos;
    }
    
    public List<Vuelo> obtenerTodosLosVuelos() {
        return new ArrayList<>(vuelos);
    }
    
    public List<Vuelo> buscarVuelos(String origen, String destino, String fecha) {
        List<Vuelo> resultados = new ArrayList<>();
        
        for (Vuelo v : vuelos) {
            boolean coincideOrigen = origen.isEmpty() || 
                v.getOrigen().toLowerCase().contains(origen.toLowerCase());
            boolean coincideDestino = destino.isEmpty() || 
                v.getDestino().toLowerCase().contains(destino.toLowerCase());
            boolean coincideFecha = fecha.isEmpty() || 
                v.getFechaSalida().contains(fecha);
            
            if (coincideOrigen && coincideDestino && coincideFecha) {
                resultados.add(v);
            }
        }
        
        return resultados;
    }
}