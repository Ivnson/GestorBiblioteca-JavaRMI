/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package bibliotecaservidor;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
/**
 *
 * @author ivan
 */
public class Servidor {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            // 1. ARRANCAMOS EL REGISTRO RMI EN EL PUERTO POR DEFECTO (1099)
            LocateRegistry.createRegistry(1099);

            // 2. CREAMOS UNA INSTANCIA DE LA CLASE 
            GestorBibliotecaImplementacion gestor = new GestorBibliotecaImplementacion();

            // 3. PUBLICAMOS EL OBJETO EN LA RED PARA QUE EL CLIENTE PUEDA ENCONTRARLO
            Naming.rebind("rmi://localhost:1099/GestorBiblioteca", gestor);

            System.out.println("SERVIDOR RMI DE LA BIBLIOTECA ARRANCADO CORRECTAMENTE.");
            System.out.println("ESPERANDO CONEXIONES DE CLIENTES...");

        } catch (Exception e) {
            System.out.println("ERROR AL ARRANCAR EL SERVIDOR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
}
