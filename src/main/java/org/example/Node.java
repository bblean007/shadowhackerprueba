package org.example;

public class Node {
    private final int id;
    private String owner;

    public Node(int id) {
        this.id = id;
        this.owner = null;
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
