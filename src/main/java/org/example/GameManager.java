package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Gestiona el estado global del juego (Singleton).
 * Es el punto central de sincronización para evitar condiciones de carrera.
 */
public class GameManager {
    private static GameManager instance;
    private final List<Node> nodes;
    private final Map<String, Integer> scores; // Puntuaciones thread-safe
    private final List<Consumer<String>> listeners; // Callbacks para notificaciones en tiempo real

    private GameManager() {
        nodes = new ArrayList<>();
        scores = new ConcurrentHashMap<>();
        listeners = new CopyOnWriteArrayList<>();
        // Inicialización de la red con 10 nodos
        for (int i = 1; i <= 10; i++) {
            nodes.add(new Node(i));
        }
    }

    // Patrón Singleton para asegurar que todos los hilos comparten el mismo estado
    public static synchronized GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    // Registro de clientes para recibir actualizaciones en vivo
    public void subscribe(Consumer<String> listener) {
        listeners.add(listener);
    }

    public void unsubscribe(Consumer<String> listener) {
        listeners.remove(listener);
    }

    // Envía mensajes a todos los jugadores conectados
    private void broadcast(String message) {
        for (Consumer<String> listener : listeners) {
            try {
                listener.accept(message);
            } catch (Exception e) {
                // Error al enviar a un cliente específico, se ignora
            }
        }
    }

    /**
     * Lógica sincronizada para hackear un nodo.
     * El uso de 'synchronized' asegura que dos jugadores no capturen el mismo nodo al mismo tiempo.
     */
    public synchronized String hackNode(String playerName, int nodeId) {
        if (nodeId < 1 || nodeId > nodes.size()) {
            return "ERROR: Nodo " + nodeId + " no existe.";
        }

        Node node = nodes.get(nodeId - 1);

        if (playerName.equals(node.getOwner())) {
            return "INFO: Ya controlas el nodo " + nodeId + ".";
        }

        String previousOwner = node.getOwner();
        node.setOwner(playerName);
        
        // Gestión de puntos (+10 al atacante, -10 al defensor si perdiera el nodo)
        scores.put(playerName, scores.getOrDefault(playerName, 0) + 10);
        if (previousOwner != null) {
            scores.put(previousOwner, Math.max(0, scores.getOrDefault(previousOwner, 0) - 10));
        }

        // Notificar a todos sobre el evento de hackeo
        String msg = "EVENT: El jugador " + playerName + " ha capturado el Nodo " + nodeId;
        if (previousOwner != null) {
            msg += " (antes de " + previousOwner + ")";
        }
        broadcast(msg);

        return "SUCCESS: Has capturado el nodo " + nodeId + ".";
    }

    // Devuelve una representación visual del mapa y puntuaciones
    public synchronized String getStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- ESTADO DE LA RED ---\n");
        for (Node node : nodes) {
            sb.append("Nodo ").append(node.getId()).append(": ");
            sb.append(node.isCaptured() ? "[" + node.getOwner() + "]" : "[LIBRE]");
            sb.append("\n");
        }
        sb.append("--- PUNTUACIONES ---\n");
        if (scores.isEmpty()) sb.append("(Sin registros)\n");
        scores.forEach((player, score) -> sb.append(player).append(": ").append(score).append("\n"));
        return sb.toString();
    }
}
