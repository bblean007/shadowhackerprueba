package org.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Punto de entrada del servidor de Shadow Hackers.
 */
public class Server {
    public static void main(String[] args) {
        int port = 12345;
        
        // Configuración de puerto dinámica para despliegue en la nube
        String envPort = System.getenv("PORT");
        if (envPort != null) {
            try {
                port = Integer.parseInt(envPort);
            } catch (NumberFormatException e) {
                System.err.println("Puerto inválido, usando default: " + port);
            }
        }

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Shadow Hackers Server iniciado en puerto " + port);

            // Bucle infinito para aceptar múltiples conexiones
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nuevo hacker conectado desde: " + clientSocket.getInetAddress());
                
                // Cada cliente se maneja en un hilo independiente para no bloquear el servidor
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            System.err.println("Error fatal en el servidor: " + e.getMessage());
        }
    }
}
