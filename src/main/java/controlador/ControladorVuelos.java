package controlador;

import modelo.*;
import vista.frmVuelos;
import javax.swing.*;
import java.util.*;

public class ControladorVuelos {
    private frmVuelos vista;
    private List<Vuelo> vuelos;
    
    public ControladorVuelos(frmVuelos vista) {
        this.vista = vista;
        this.vuelos = cargarVuelos();
        mostrarVuelos();
    }
    
    private List<Vuelo> cargarVuelos() {
        List<Vuelo> listaVuelos = new ArrayList<>();
        List<String[]> datos = GestorArchivos.leerVuelos();
        
        for (String[] fila : datos) {
            if (fila.length >= 8) {
                Vuelo vuelo = new Vuelo(
                    fila[0], fila[1], fila[2], fila[3], fila[4],
                    Double.parseDouble(fila[5]),
                    Integer.parseInt(fila[6]),
                    fila[7]
                );
                listaVuelos.add(vuelo);
            }
        }
        
        return listaVuelos;
    }
    
    private void mostrarVuelos() {
        // Crear tabla simple
        String[] columnas = {"Código", "Origen", "Destino", "Salida", "Llegada", "Precio", "Asientos"};
        Object[][] datos = new Object[vuelos.size()][7];
        
        for (int i = 0; i < vuelos.size(); i++) {
            Vuelo v = vuelos.get(i);
            datos[i][0] = v.getCodigo();
            datos[i][1] = v.getOrigen();
            datos[i][2] = v.getDestino();
            datos[i][5] = "$" + v.getPrecio();
            datos[i][6] = v.getAsientos();
        }
        
        vista.mostrarTabla(datos, columnas);
    }
    
    public void buscarVuelos(String origen, String destino) {
        List<Vuelo> resultados = new ArrayList<>();
        
        for (Vuelo v : vuelos) {
            boolean coincideOrigen = origen.isEmpty() || v.getOrigen().equalsIgnoreCase(origen);
            boolean coincideDestino = destino.isEmpty() || v.getDestino().equalsIgnoreCase(destino);
            
            if (coincideOrigen && coincideDestino) {
                resultados.add(v);
            }
        }
        
        mostrarResultados(resultados);
    }
    
    private void mostrarResultados(List<Vuelo> resultados) {
        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "No se encontraron vuelos", "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(vista, "Encontrados: " + resultados.size() + " vuelos", "Resultados", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}