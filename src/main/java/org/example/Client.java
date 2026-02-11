package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * Cliente de consola para conectarse al juego.
 */
public class Client {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 12345;

        // Permite pasar el host y puerto por argumentos (ej: java Client monorail.rlwy.net 12345)
        if (args.length >= 1) host = args[0];
        if (args.length >= 2) port = Integer.parseInt(args[1]);

        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado a la red de Shadow Hackers (" + host + ")");

            // HILO DE LECTURA: Recibe mensajes del servidor en cualquier momento (asíncrono)
            Thread readerThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println("\n[SERVER]: " + serverMessage);
                        System.out.print("> "); // Prompt visual
                    }
                } catch (IOException e) {
                    System.out.println("\nConexión con el servidor cerrada.");
                    System.exit(0);
                }
            });
            readerThread.start();

            // HILO PRINCIPAL: Captura la entrada del teclado y la envía al servidor
            System.out.print("> ");
            while (scanner.hasNextLine()) {
                String input = scanner.nextLine();
                out.println(input);
                if ("EXIT".equalsIgnoreCase(input.trim())) {
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println("No se pudo conectar: " + e.getMessage());
        }
    }
}
