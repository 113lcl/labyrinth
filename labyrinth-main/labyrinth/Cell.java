package org.example;

public class Cell {
    public final int col;
    public final int row;
    private final boolean[] doors = new boolean[4];
    private final boolean[] initialDoors = new boolean[4];
    public boolean visited = false;
    public boolean onPath = false;
    public boolean hasBomb = false;
    public boolean bombExploded = false;

    public Cell(int col, int row) {
        this.col = col;
        this.row = row;
    }

    public boolean hasDoor(Directions d) {
        return doors[d.ordinal()];
    }

    public void setDoor(Directions d, boolean open) {
        doors[d.ordinal()] = open;
    }

    public boolean hasInitialDoor(Directions d) {
        return initialDoors[d.ordinal()];
    }

    public void setInitialDoor(Directions d, boolean val) {
        initialDoors[d.ordinal()] = val;
    }

    public int countOpenDoors() {
        int c = 0;
        for (boolean b : doors) if (b) c++;
        return c;
    }
}
