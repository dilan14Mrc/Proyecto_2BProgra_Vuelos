package modelo;

import java.io.*;
import java.util.*;

public class GestorArchivos {
    
    // Método SUPER simple para leer vuelos
    public static List<String[]> leerVuelos() {
        List<String[]> datos = new ArrayList<>();
        
        try {
            File archivo = new File("vuelos.csv");
            Scanner scanner = new Scanner(archivo);
            
            // Saltar la primera línea (encabezados)
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
            
            // Leer cada línea
            while (scanner.hasNextLine()) {
                String linea = scanner.nextLine();
                String[] partes = linea.split(",");
                datos.add(partes);
            }
            
            scanner.close();
            System.out.println("Vuelos leídos: " + datos.size());
            
        } catch (FileNotFoundException e) {
            System.out.println("Archivo no encontrado. Creando uno de ejemplo...");
            crearArchivoEjemplo();
            return leerVuelos(); // Intentar de nuevo
        }
        
        return datos;
    }
    
    private static void crearArchivoEjemplo() {
        try {
            PrintWriter writer = new PrintWriter("vuelos.csv");
            writer.println("codigo,origen,destino,fecha_salida,fecha_llegada,precio,asientos_disponibles,avion");
            writer.println("VF101,Guayaquil,Quito,2024-01-20 08:00,2024-01-20 09:00,150.00,120,Boeing 737-800");
            writer.println("VF102,Quito,Guayaquil,2024-01-20 10:00,2024-01-20 11:00,150.00,115,Airbus A320");
            writer.close();
            System.out.println("Archivo de ejemplo creado.");
        } catch (IOException e) {
            System.out.println("Error creando archivo: " + e.getMessage());
        }
    }
}