
package com.mycompany.vuelosfis1;
import vista.frmLogin;
import vista.frmVuelos;
import javax.swing.*;

public class VuelosFIS1 {
    public static void main(String[] args) {
        // Hacer que la aplicación se vea bien

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Crear y mostrar ventana
        SwingUtilities.invokeLater(() -> {
            frmVuelos ventana = new frmVuelos();
            ventana.setVisible(true);
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        });
    }
}