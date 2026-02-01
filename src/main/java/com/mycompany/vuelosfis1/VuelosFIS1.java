package com.mycompany.vuelosfis1;

import vista.frmLogin;

public class VuelosFIS1 {
    public static void main(String[] args) {
        System.out.println("=== INICIANDO SISTEMA DE VUELOS FIS ===");
        
        // Crear y mostrar el formulario de login
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                frmLogin login = new frmLogin();
                login.setVisible(true);
                System.out.println("Formulario de login abierto");
                
                // Puedes probar acceder a los componentes (opcional)
                // login.getTxtUsuario().setText("admin"); // Esto necesitaría getters
            }
        });
    }
}