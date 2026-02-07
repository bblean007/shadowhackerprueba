package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class GameManager {
    private static GameManager instance;
    private final List<Node> nodes;
    private final Map<String, Integer> scores;
    private final List<Consumer<String>> listeners;

    private GameManager() {
        nodes = new ArrayList<>();
        scores = new ConcurrentHashMap<>();
        listeners = new CopyOnWriteArrayList<>();
        // Inicializar 10 nodos
        for (int i = 1; i <= 10; i++) {
            nodes.add(new Node(i));
        }
    }

    public static synchronized GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    public void subscribe(Consumer<String> listener) {
        listeners.add(listener);
    }

    public void unsubscribe(Consumer<String> listener) {
        listeners.remove(listener);
    }

    private void broadcast(String message) {
        for (Consumer<String> listener : listeners) {
            try {
                listener.accept(message);
            } catch (Exception e) {
                // Ignorar errores de envío individuales
            }
        }
    }

    // Método sincronizado para capturar nodo
    public synchronized String hackNode(String playerName, int nodeId) {
        // Validar nodo
        if (nodeId < 1 || nodeId > nodes.size()) {
            return "ERROR: Nodo " + nodeId + " no existe.";
        }

        Node node = nodes.get(nodeId - 1);

        // Si ya es del jugador
        if (playerName.equals(node.getOwner())) {
            return "INFO: Ya controlas el nodo " + nodeId + ".";
        }

        String previousOwner = node.getOwner();
        node.setOwner(playerName);
        
        // Actualizar puntuación
        scores.put(playerName, scores.getOrDefault(playerName, 0) + 10);
        if (previousOwner != null) {
            scores.put(previousOwner, Math.max(0, scores.getOrDefault(previousOwner, 0) - 10));
        }

        String msg = "EVENT: El jugador " + playerName + " ha capturado el Nodo " + nodeId;
        if (previousOwner != null) {
            msg += " (antes de " + previousOwner + ")";
        }
        broadcast(msg);

        return "SUCCESS: Has capturado el nodo " + nodeId + ".";
    }

    public synchronized String getStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- ESTADO DE LA RED ---\n");
        for (Node node : nodes) {
            sb.append("Nodo ").append(node.getId()).append(": ");
            if (node.isCaptured()) {
                sb.append("[").append(node.getOwner()).append("]");
            } else {
                sb.append("[LIBRE]");
            }
            sb.append("\n");
        }
        sb.append("--- PUNTUACIONES ---\n");
        scores.forEach((player, score) -> sb.append(player).append(": ").append(score).append("\n"));
        return sb.toString();
    }
}
