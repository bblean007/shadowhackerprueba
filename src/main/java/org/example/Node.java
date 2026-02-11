package org.example;

/**
 * Representa un nodo virtual dentro de la red del juego.
 */
public class Node {
    private final int id;
    private String owner; // Nombre del jugador que controla el nodo

    public Node(int id) {
        this.id = id;
        this.owner = null; // Inicialmente el nodo está libre
    }

    public int getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public boolean isCaptured() {
        return owner != null;
    }
}
