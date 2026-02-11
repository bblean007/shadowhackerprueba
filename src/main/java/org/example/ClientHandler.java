package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Maneja la lógica de comunicación con un jugador específico.
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String playerName;
    private final GameManager gameManager;
    private Consumer<String> notificationListener;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.gameManager = GameManager.getInstance();
    }

    @Override
    public void run() {
        try {
            // Canales de comunicación: out (enviar), in (recibir)
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("Bienvenido a Shadow Hackers!");
            out.println("Introduce tu nombre de usuario:");
            
            playerName = in.readLine();
            if (playerName == null || playerName.trim().isEmpty()) {
                playerName = "Jugador-" + socket.getPort();
            }

            out.println("Hola " + playerName + ". Comandos: HACK <id>, STATUS, EXIT");

            // Suscribir este cliente a los eventos globales del juego
            notificationListener = message -> out.println(message);
            gameManager.subscribe(notificationListener);

            String inputLine;
            // Bucle de comandos del protocolo
            while ((inputLine = in.readLine()) != null) {
                String[] parts = inputLine.trim().split("\\s+");
                String command = parts[0].toUpperCase();

                if ("EXIT".equals(command)) {
                    out.println("Cerrando sesión...");
                    break;
                } else if ("STATUS".equals(command)) {
                    out.println(gameManager.getStatus());
                } else if ("HACK".equals(command)) {
                    if (parts.length < 2) {
                        out.println("Uso: HACK <id_nodo>");
                    } else {
                        try {
                            int nodeId = Integer.parseInt(parts[1]);
                            // Delegar la acción al GameManager (sincronizado)
                            String result = gameManager.hackNode(playerName, nodeId);
                            out.println(result);
                        } catch (NumberFormatException e) {
                            out.println("Error: El ID debe ser un número.");
                        }
                    }
                } else {
                    out.println("Comando no reconocido.");
                }
            }

        } catch (IOException e) {
            System.err.println("Conexión perdida con " + playerName);
        } finally {
            cleanup();
        }
    }

    private void cleanup() {
        if (notificationListener != null) {
            gameManager.unsubscribe(notificationListener);
        }
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("Hacker desconectado: " + playerName);
    }
}
