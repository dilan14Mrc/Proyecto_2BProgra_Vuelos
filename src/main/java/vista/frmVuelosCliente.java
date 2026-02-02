package vista;

import dao.VueloDAO;
import modelo.Vuelo;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Random;
import java.util.ArrayList;

public class frmVuelosCliente extends JFrame {
    private List<Vuelo> vuelos;
    private VueloDAO vueloDAO;
    private DefaultTableModel modeloTabla;
    private Random random;
    private List<String> ciudadesDisponibles;
    
    public frmVuelosCliente() {
        initComponents();
        random = new Random();
        vueloDAO = new VueloDAO();
        ciudadesDisponibles = new ArrayList<>();
        configurarTabla();
        inicializarSistema();
        agregarEventosManuales();
        // Estos métodos deben implementarse:
        configurarSugerencias();
    }
    
    private void configurarTabla() {
        String[] columnas = {"Código", "Origen", "Destino", "Salida", "Llegada", "Precio", "Asientos", "Avión"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tblVuelos.setModel(modeloTabla);
        
        // Agregar una fila instructiva
        modeloTabla.addRow(new Object[]{
            "-----", "-----", "-----", "-----", "-----", "-----", "-----", 
            "← Complete Origen, Destino y Fecha → BUSCAR"
        });
    }
    
    private void inicializarSistema() {
        vuelos = vueloDAO.obtenerTodosLosVuelos();
        
        if (vuelos == null || vuelos.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No se pudieron cargar vuelos desde el archivo CSV.\n" +
                "El archivo 'vuelos.csv' está vacío o no existe en:\n" +
                "src/main/resources/cvs/vuelos.csv\n\n" +
                "Agregue vuelos al archivo CSV.",
                "CSV vacío o no encontrado",
                JOptionPane.ERROR_MESSAGE);
            
            vuelos = new ArrayList<>();
        } else {
            System.out.println("✅ Sistema cargado con " + vuelos.size() + " vuelos del CSV");
        }
        
        // Extraer ciudades disponibles del CSV
        extraerCiudadesDisponibles();
    }
    
    // MÉTODO IMPLEMENTADO: extraerCiudadesDisponibles
    private void extraerCiudadesDisponibles() {
        ciudadesDisponibles.clear();
        if (vuelos != null) {
            for (Vuelo vuelo : vuelos) {
                if (!ciudadesDisponibles.contains(vuelo.getOrigen())) {
                    ciudadesDisponibles.add(vuelo.getOrigen());
                }
                if (!ciudadesDisponibles.contains(vuelo.getDestino())) {
                    ciudadesDisponibles.add(vuelo.getDestino());
                }
            }
        }
        System.out.println("Ciudades en CSV: " + ciudadesDisponibles);
    }
    
    // MÉTODO IMPLEMENTADO: configurarSugerencias
    private void configurarSugerencias() {
        // Sugerencias mientras se escribe en Origen
        txtOrigen.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { mostrarSugerenciaOrigen(); }
            @Override
            public void removeUpdate(DocumentEvent e) { mostrarSugerenciaOrigen(); }
            @Override
            public void changedUpdate(DocumentEvent e) { mostrarSugerenciaOrigen(); }
            
            private void mostrarSugerenciaOrigen() {
                String texto = txtOrigen.getText().trim();
                if (texto.length() > 0) {
                    for (String ciudad : ciudadesDisponibles) {
                        if (ciudad.toLowerCase().startsWith(texto.toLowerCase())) {
                            txtOrigen.setToolTipText("Sugerencia: " + ciudad);
                            return;
                        }
                    }
                }
                if (!ciudadesDisponibles.isEmpty()) {
                    txtOrigen.setToolTipText("Ciudades disponibles: " + String.join(", ", ciudadesDisponibles));
                } else {
                    txtOrigen.setToolTipText("Ingrese una ciudad");
                }
            }
        });
        
        // Sugerencias mientras se escribe en Destino
        txtDestino.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { mostrarSugerenciaDestino(); }
            @Override
            public void removeUpdate(DocumentEvent e) { mostrarSugerenciaDestino(); }
            @Override
            public void changedUpdate(DocumentEvent e) { mostrarSugerenciaDestino(); }
            
            private void mostrarSugerenciaDestino() {
                String texto = txtDestino.getText().trim();
                if (texto.length() > 0) {
                    for (String ciudad : ciudadesDisponibles) {
                        if (ciudad.toLowerCase().startsWith(texto.toLowerCase())) {
                            txtDestino.setToolTipText("Sugerencia: " + ciudad);
                            return;
                        }
                    }
                }
                if (!ciudadesDisponibles.isEmpty()) {
                    txtDestino.setToolTipText("Ciudades disponibles: " + String.join(", ", ciudadesDisponibles));
                } else {
                    txtDestino.setToolTipText("Ingrese una ciudad");
                }
            }
        });
    }
    
    private void agregarEventosManuales() {
        btnReservar.addActionListener(e -> reservarVuelo());
        btnMisReservas.addActionListener(e -> verMisReservas());
        
        tblVuelos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    reservarVuelo();
                }
            }
        });
    }
    
    // ========== MÉTODO BUSCAR VUELOS ==========
    
    private void buscarVuelos() {
        // Limpiar tabla
        modeloTabla.setRowCount(0);
        
        String origen = txtOrigen.getText().trim();
        String destino = txtDestino.getText().trim();
        String fecha = txtDestino1.getText().trim();
        
        // VALIDACIONES
        if (origen.isEmpty() || destino.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Debe ingresar tanto ORIGEN como DESTINO",
                "Campos requeridos",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (fecha.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Debe ingresar la FECHA de salida\nFormato: YYYY-MM-DD",
                "Fecha requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!fecha.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this,
                "Formato de fecha incorrecto\nUse: YYYY-MM-DD\nEjemplo: 2024-01-20",
                "Fecha inválida",
                JOptionPane.WARNING_MESSAGE);
            txtDestino1.requestFocus();
            return;
        }
        
        // MÉTODO IMPLEMENTADO: capitalizar
        origen = capitalizar(origen);
        destino = capitalizar(destino);
        
        // Buscar en vuelos del CSV
        int encontrados = 0;
        
        for (Vuelo vuelo : vuelos) {
            boolean coincideOrigen = vuelo.getOrigen().equalsIgnoreCase(origen);
            boolean coincideDestino = vuelo.getDestino().equalsIgnoreCase(destino);
            boolean coincideFecha = vuelo.getFechaSalida().startsWith(fecha);
            
            if (coincideOrigen && coincideDestino && coincideFecha) {
                modeloTabla.addRow(vuelo.toArray());
                encontrados++;
            }
        }
        
        // Si no se encontraron vuelos en el CSV
        if (encontrados == 0) {
            int respuesta = JOptionPane.showConfirmDialog(this,
                "No hay vuelos de " + origen + " a " + destino + " el " + fecha + "\n\n" +
                "¿Desea crear un nuevo vuelo con estos datos?\n" +
                "(El vuelo se creará en memoria, no en el CSV)",
                "Vuelo no encontrado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (respuesta == JOptionPane.YES_OPTION) {
                // MÉTODO IMPLEMENTADO: crearNuevoVuelo
                crearNuevoVuelo(origen, destino, fecha);
                // Mostrar el nuevo vuelo creado
                Vuelo nuevoVuelo = vuelos.get(vuelos.size() - 1);
                modeloTabla.addRow(nuevoVuelo.toArray());
                encontrados = 1;
                
                // Agregar ciudades a la lista si no existen
                if (!ciudadesDisponibles.contains(origen)) {
                    ciudadesDisponibles.add(origen);
                }
                if (!ciudadesDisponibles.contains(destino)) {
                    ciudadesDisponibles.add(destino);
                }
            }
        }
        
        // MÉTODO IMPLEMENTADO: actualizarTituloResultados
        actualizarTituloResultados(encontrados, origen, destino, fecha);
    }
    
    // MÉTODO IMPLEMENTADO: capitalizar
    private String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }
        // Convertir primera letra a mayúscula y el resto a minúscula
        return texto.substring(0, 1).toUpperCase() + texto.substring(1).toLowerCase();
    }
    
    // MÉTODO IMPLEMENTADO: crearNuevoVuelo
    private void crearNuevoVuelo(String origen, String destino, String fecha) {
        // Generar código único basado en vuelos existentes
        int maxCodigo = 100;
        for (Vuelo vuelo : vuelos) {
            try {
                String codigoNum = vuelo.getCodigo().replaceAll("[^0-9]", "");
                int num = Integer.parseInt(codigoNum);
                if (num > maxCodigo) maxCodigo = num;
            } catch (NumberFormatException e) {
                // Ignorar si no tiene número
            }
        }
        
        String nuevoCodigo = "VF" + (maxCodigo + 1);
        
        // Generar hora aleatoria
        int horaSalida = 6 + random.nextInt(17); // 6-22
        int minutoSalida = random.nextInt(4) * 15; // 0, 15, 30, 45
        
        // Calcular hora de llegada (vuelo de 45 min a 2 horas)
        int duracion = 45 + random.nextInt(76); // 45-120 minutos
        int horaLlegada = horaSalida + (duracion / 60);
        int minutoLlegada = minutoSalida + (duracion % 60);
        
        if (minutoLlegada >= 60) {
            horaLlegada++;
            minutoLlegada -= 60;
        }
        
        // Formatear horas
        String horaSalidaStr = String.format("%02d:%02d", horaSalida, minutoSalida);
        String horaLlegadaStr = String.format("%02d:%02d", horaLlegada, minutoLlegada);
        
        // Generar precio basado en distancia (simulado)
        double precioBase = 100.0;
        if ((origen.equals("Quito") && destino.equals("Guayaquil")) || 
            (origen.equals("Guayaquil") && destino.equals("Quito"))) {
            precioBase = 150.0;
        }
        double precio = precioBase + random.nextDouble() * 50;
        precio = Math.round(precio * 100.0) / 100.0;
        
        // Generar asientos disponibles
        int asientos = 30 + random.nextInt(121); // 30-150 asientos
        
        // Seleccionar avión
        String[] aviones = {"Boeing 737-800", "Airbus A320", "Airbus A319", "Embraer E190", "ATR 72-600"};
        String avion = aviones[random.nextInt(aviones.length)];
        
        // Crear y agregar el nuevo vuelo (solo en memoria)
        Vuelo nuevoVuelo = new Vuelo(
            nuevoCodigo,
            origen,
            destino,
            fecha + " " + horaSalidaStr,
            fecha + " " + horaLlegadaStr,
            precio,
            asientos,
            avion
        );
        
        vuelos.add(nuevoVuelo);
        
        System.out.println("✈️ Nuevo vuelo creado en memoria: " + nuevoCodigo);
        System.out.println("   Ruta: " + origen + " → " + destino);
        System.out.println("   Fecha: " + fecha);
        System.out.println("   Precio: $" + precio);
        System.out.println("   Asientos: " + asientos);
    }
    
    // MÉTODO IMPLEMENTADO: actualizarTituloResultados
    private void actualizarTituloResultados(int encontrados, String origen, String destino, String fecha) {
        if (encontrados > 0) {
            setTitle("Vuelos " + origen + " → " + destino + " (" + fecha + ") - " + 
                    encontrados + " encontrado(s)");
        } else {
            setTitle("Gestión de Vuelos");
        }
    }
    
    private void limpiarBusqueda() {
        // Limpiar campos
        txtOrigen.setText("");
        txtDestino.setText("");
        txtDestino1.setText("");
        
        // Limpiar tabla y mostrar mensaje instructivo
        modeloTabla.setRowCount(0);
        modeloTabla.addRow(new Object[]{
            "-----", "-----", "-----", "-----", "-----", "-----", "-----", 
            "← Complete Origen, Destino y Fecha → BUSCAR"
        });
        
        // Restaurar título
        setTitle("Gestión de Vuelos");
        
        // Poner foco en el primer campo
        txtOrigen.requestFocus();
    }
    
    private void reservarVuelo() {
        int fila = tblVuelos.getSelectedRow();
        
        if (fila == -1 || fila >= modeloTabla.getRowCount()) {
            JOptionPane.showMessageDialog(this,
                "Seleccione un vuelo de la tabla primero",
                "Selección requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Verificar que no sea la fila de instrucciones
        Object primerValor = tblVuelos.getValueAt(fila, 0);
        if (primerValor == null || primerValor.toString().contains("-----")) {
            JOptionPane.showMessageDialog(this,
                "Por favor, primero BUSQUE vuelos y seleccione uno",
                "Seleccione un vuelo real",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String codigo = tblVuelos.getValueAt(fila, 0).toString();
        Vuelo vueloSeleccionado = null;
        
        for (Vuelo vuelo : vuelos) {
            if (vuelo.getCodigo().equals(codigo)) {
                vueloSeleccionado = vuelo;
                break;
            }
        }
        
        if (vueloSeleccionado == null) return;
        
        if (vueloSeleccionado.getAsientosDisponibles() <= 0) {
            JOptionPane.showMessageDialog(this,
                "No hay asientos disponibles en este vuelo",
                "Sin disponibilidad",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Confirmar reserva del vuelo " + vueloSeleccionado.getCodigo() + "?\n" +
            "Ruta: " + vueloSeleccionado.getOrigen() + " → " + vueloSeleccionado.getDestino() + "\n" +
            "Fecha: " + vueloSeleccionado.getFechaSalida().split(" ")[0] + "\n" +
            "Hora: " + vueloSeleccionado.getFechaSalida().split(" ")[1] + "\n" +
            "Precio: $" + String.format("%.2f", vueloSeleccionado.getPrecio()) + "\n" +
            "Asientos disponibles: " + vueloSeleccionado.getAsientosDisponibles(),
            "Confirmar Reserva",
            JOptionPane.YES_NO_OPTION);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            int nuevosAsientos = vueloSeleccionado.getAsientosDisponibles() - 1;
            vueloSeleccionado.setAsientosDisponibles(nuevosAsientos);
            tblVuelos.setValueAt(String.valueOf(nuevosAsientos), fila, 6);
            
            JOptionPane.showMessageDialog(this,
                "✅ Reserva confirmada para el vuelo " + vueloSeleccionado.getCodigo() + "\n" +
                "Localizador: RES-" + vueloSeleccionado.getCodigo() + "-" + System.currentTimeMillis(),
                "Reserva Exitosa",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void verMisReservas() {
        JOptionPane.showMessageDialog(this,
            "Esta función mostraría todas sus reservas.\n" +
            "Implementación pendiente.",
            "Mis Reservas",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void volverMenu() {
        frmPrincipal principal = new frmPrincipal();
        principal.setVisible(true);
        this.dispose();
    }
    



   
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVuelos = new javax.swing.JTable();
        jblTitulo = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtOrigen = new javax.swing.JTextField();
        txtDestino = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        btnLimpiar = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        txtDestino1 = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        btnReservar = new javax.swing.JButton();
        btnMisReservas = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 153, 153));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblVuelos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblVuelos);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 280, 600, 160));

        jblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jblTitulo.setText("Gestión de Vuelos");
        jPanel1.add(jblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(46, 24, -1, -1));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setText("Origen:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Destino:");

        txtOrigen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtOrigenActionPerformed(evt);
            }
        });

        txtDestino.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDestinoActionPerformed(evt);
            }
        });

        btnBuscar.setBackground(new java.awt.Color(51, 102, 255));
        btnBuscar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBuscar.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Buscar Vuelos");

        btnLimpiar.setBackground(new java.awt.Color(153, 153, 153));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Fecha:");

        txtDestino1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDestino1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(30, 30, 30)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtOrigen)
                                    .addComponent(txtDestino)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(btnBuscar)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 38, Short.MAX_VALUE)
                                        .addComponent(btnLimpiar))))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(30, 30, 30)
                                .addComponent(txtDestino1)))))
                .addContainerGap(74, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addGap(4, 4, 4)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDestino1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBuscar)
                    .addComponent(btnLimpiar))
                .addGap(22, 22, 22))
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 70, 370, 180));

        btnReservar.setBackground(new java.awt.Color(51, 255, 51));
        btnReservar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnReservar.setForeground(new java.awt.Color(255, 255, 255));
        btnReservar.setText("Reservar");

        btnMisReservas.setBackground(new java.awt.Color(102, 51, 255));
        btnMisReservas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnMisReservas.setForeground(new java.awt.Color(255, 255, 255));
        btnMisReservas.setText("Mis Reservas");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnMisReservas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnReservar, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(btnReservar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnMisReservas, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 280, 140, 160));

        btnVolver.setBackground(new java.awt.Color(153, 153, 153));
        btnVolver.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVolver.setForeground(new java.awt.Color(255, 255, 255));
        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });
        jPanel1.add(btnVolver, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 450, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscarVuelos();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void txtDestinoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDestinoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinoActionPerformed

    private void txtOrigenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtOrigenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtOrigenActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
       limpiarBusqueda();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        volverMenu();
    }//GEN-LAST:event_btnVolverActionPerformed

    private void txtDestino1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDestino1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestino1ActionPerformed

    /**
     * @param args the command line arguments
     */
   public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(frmVuelosCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new frmVuelosCliente().setVisible(true);
            }
        });
    
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnMisReservas;
    private javax.swing.JButton btnReservar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel jblTitulo;
    private javax.swing.JTable tblVuelos;
    private javax.swing.JTextField txtDestino;
    private javax.swing.JTextField txtDestino1;
    private javax.swing.JTextField txtOrigen;
    // End of variables declaration//GEN-END:variables
}
