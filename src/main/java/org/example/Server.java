package org.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) {
        int port = 12345;
        // Permitir configuración por variable de entorno (útil para Railway/Render)
        String envPort = System.getenv("PORT");
        if (envPort != null) {
            try {
                port = Integer.parseInt(envPort);
            } catch (NumberFormatException e) {
                System.err.println("Puerto inválido en variable de entorno, usando default: " + port);
            }
        }

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Shadow Hackers Server iniciado en puerto " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nuevo cliente conectado desde: " + clientSocket.getInetAddress());
                
                // Crear un nuevo hilo para manejar al cliente
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
