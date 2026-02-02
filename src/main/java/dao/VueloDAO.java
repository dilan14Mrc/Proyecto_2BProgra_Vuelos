package dao;

import modelo.Vuelo;
import java.io.*;
import java.util.*;

public class VueloDAO {
    
    public List<Vuelo> obtenerTodosLosVuelos() {
        List<Vuelo> vuelos = new ArrayList<>();
        
        try {
            // CAMBIA ESTA LÍNEA: Agrega "cvs/" antes del nombre del archivo
            InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("cvs/vuelos.csv");
            
            if (inputStream == null) {
                System.err.println("❌ No se encontró el archivo: cvs/vuelos.csv");
                System.err.println("✅ Buscando en: vuelos.csv (sin carpeta)...");
                
                // Intenta sin la carpeta por si acaso
                inputStream = getClass().getClassLoader()
                    .getResourceAsStream("vuelos.csv");
                    
                if (inputStream == null) {
                    System.err.println("❌ Tampoco se encontró vuelos.csv en resources");
                    return vuelos;
                }
            }
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String linea;
            boolean primeraLinea = true;
            
            while ((linea = reader.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false; // Saltar encabezado
                    continue;
                }
                
                // Parsear línea CSV
                String[] datos = parseCSVLine(linea);
                
                if (datos.length >= 8) {
                    try {
                        String codigo = datos[0].trim();
                        String origen = datos[1].trim();
                        String destino = datos[2].trim();
                        String fechaSalida = datos[3].trim();
                        String fechaLlegada = datos[4].trim();
                        double precio = Double.parseDouble(datos[5].trim());
                        int asientos = Integer.parseInt(datos[6].trim());
                        String avion = datos[7].trim();
                        
                        Vuelo vuelo = new Vuelo(codigo, origen, destino, fechaSalida,
                                                fechaLlegada, precio, asientos, avion);
                        vuelos.add(vuelo);
                        
                    } catch (NumberFormatException e) {
                        System.err.println("⚠️ Error en formato numérico: " + linea);
                    }
                } else {
                    System.err.println("⚠️ Línea con menos de 8 campos: " + linea);
                }
            }
            
            reader.close();
            System.out.println("✅ Se cargaron " + vuelos.size() + " vuelos desde CSV");
            
        } catch (Exception e) {
            System.err.println("❌ Error crítico: " + e.getMessage());
            e.printStackTrace();
        }
        
        return vuelos;
    }
    
    private String[] parseCSVLine(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder campoActual = new StringBuilder();
        boolean dentroDeComillas = false;
        
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            
            if (c == '"') {
                dentroDeComillas = !dentroDeComillas;
            } else if (c == ',' && !dentroDeComillas) {
                campos.add(campoActual.toString());
                campoActual = new StringBuilder();
            } else {
                campoActual.append(c);
            }
        }
        campos.add(campoActual.toString());
        
        return campos.toArray(new String[0]);
    }
    
    // Método para DEBUG: Ver qué archivos hay en resources
    public static void listarArchivosResources() {
        try {
            System.out.println("=== ARCHIVOS EN RESOURCES ===");
            
            // Intenta listar archivos en resources
            InputStream lista = VueloDAO.class.getClassLoader()
                .getResourceAsStream("");
            
            if (lista != null) {
                BufferedReader br = new BufferedReader(new InputStreamReader(lista));
                String archivo;
                while ((archivo = br.readLine()) != null) {
                    System.out.println("📄 " + archivo);
                }
                br.close();
            }
            
            // Verifica rutas específicas
            String[] rutas = {"vuelos.csv", "cvs/vuelos.csv", "resources/vuelos.csv"};
            for (String ruta : rutas) {
                InputStream test = VueloDAO.class.getClassLoader()
                    .getResourceAsStream(ruta);
                if (test != null) {
                    System.out.println("✅ ENCONTRADO: " + ruta);
                    test.close();
                } else {
                    System.out.println("❌ NO ENCONTRADO: " + ruta);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error al listar archivos: " + e.getMessage());
        }
    }
}