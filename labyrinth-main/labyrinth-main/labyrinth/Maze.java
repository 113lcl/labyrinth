package org.example;

import java.util.*;

public class Maze {
    public final int cols;
    public final int rows;
    public final Cell[][] cells;
    public Cell start;
    public Cell finish;
    private final Random rand = new Random();

    public Maze(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        cells = new Cell[cols][rows];
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                cells[c][r] = new Cell(c, r);
            }
        }
    }

    public Cell neighbor(Cell cell, Directions d) {
        int nc = cell.col;
        int nr = cell.row;
        switch (d) {
            case North:
                nr -= 1;
                break;
            case East:
                nc += 1;
                break;
            case South:
                nr += 1;
                break;
            case West:
                nc -= 1;
                break;
        }
        if (nc < 0 || nc >= cols || nr < 0 || nr >= rows) return null;
        return cells[nc][nr];
    }

    private Directions opposite(Directions d) {
        switch (d) {
            case North:
                return Directions.South;
            case South:
                return Directions.North;
            case East:
                return Directions.West;
            default:
                return Directions.East;
        }
    }

    public void generateDFS(int startCol, int startRow) {
        // New behavior: generate a single self-avoiding random path from top-left to bottom-left
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                Cell cell = cells[c][r];
                cell.visited = false;
                cell.onPath = false;
                for (Directions d : Directions.values()) {
                    cell.setDoor(d, false);
                    cell.setInitialDoor(d, false);
                }
            }
        }
        Cell startCell = cells[0][0];
        Cell target = cells[cols - 1][rows - 1];
        startCell.visited = true;
        start = startCell;
        finish = target;

        Stack<Cell> path = new Stack<>();
        path.push(startCell);

        while (!path.isEmpty()) {
            Cell current = path.peek();
            if (current == target) {
                // mark path cells and open doors between consecutive cells on the path
                // collect main path cells
                List<Cell> mainPath = new ArrayList<>(path);
                // mark path cells and open doors between consecutive cells on the path
                for (int i = 0; i < mainPath.size(); i++) {
                    Cell p = mainPath.get(i);
                    p.onPath = true;
                    if (i + 1 < mainPath.size()) {
                        Cell q = mainPath.get(i + 1);
                        Directions dir = null;
                        if (q.col == p.col && q.row == p.row + 1) dir = Directions.South;
                        else if (q.col == p.col && q.row == p.row - 1) dir = Directions.North;
                        else if (q.col == p.col + 1 && q.row == p.row) dir = Directions.East;
                        else if (q.col == p.col - 1 && q.row == p.row) dir = Directions.West;
                        if (dir != null) {
                            p.setDoor(dir, true);
                            p.setInitialDoor(dir, true);
                            q.setDoor(opposite(dir), true);
                            q.setInitialDoor(opposite(dir), true);
                        }
                    }
                }

                // add random short branches off the main path
                for (Cell branchStart : mainPath) {
                    if (rand.nextInt(100) >= 30) continue; // ~30% chance
                    // choose initial neighbor that is free (not onPath, not visited, not finish)
                    List<Directions> candDirs = new ArrayList<>();
                    for (Directions d : Directions.values()) {
                        Cell n = neighbor(branchStart, d);
                        if (n != null && !n.onPath && !n.visited && n != target) candDirs.add(d);
                    }
                    if (candDirs.isEmpty()) continue;
                    Directions firstDir = candDirs.get(rand.nextInt(candDirs.size()));
                    Cell cur = neighbor(branchStart, firstDir);
                    if (cur == null) continue;
                    // open door between branchStart and cur
                    branchStart.setDoor(firstDir, true);
                    branchStart.setInitialDoor(firstDir, true);
                    cur.setDoor(opposite(firstDir), true);
                    cur.setInitialDoor(opposite(firstDir), true);
                    cur.visited = true;
                    cur.onPath = true;

                    int branchLen = 3 + rand.nextInt(6); // 3..8
                    Cell prev = branchStart;
                    for (int step = 1; step < branchLen; step++) {
                        // pick next neighbor for cur
                        List<Cell> nextChoices = new ArrayList<>();
                        for (Directions d : Directions.values()) {
                            Cell nb = neighbor(cur, d);
                            if (nb == null) continue;
                            if (nb == target) continue;
                            if (nb.onPath) continue;
                            if (nb.visited) continue;
                            // avoid stepping back to prev
                            if (nb.col == prev.col && nb.row == prev.row) continue;
                            nextChoices.add(nb);
                        }
                        if (nextChoices.isEmpty()) break;
                        Cell next = nextChoices.get(rand.nextInt(nextChoices.size()));
                        // determine direction from cur to next
                        Directions dir = null;
                        if (next.col == cur.col && next.row == cur.row + 1) dir = Directions.South;
                        else if (next.col == cur.col && next.row == cur.row - 1) dir = Directions.North;
                        else if (next.col == cur.col + 1 && next.row == cur.row) dir = Directions.East;
                        else if (next.col == cur.col - 1 && next.row == cur.row) dir = Directions.West;
                        if (dir == null) break;
                        // open door between cur and next
                        cur.setDoor(dir, true);
                        cur.setInitialDoor(dir, true);
                        next.setDoor(opposite(dir), true);
                        next.setInitialDoor(opposite(dir), true);
                        next.visited = true;
                        next.onPath = true;
                        prev = cur;
                        cur = next;
                    }
                }

                return;
            }
            List<Cell> neighbors = new ArrayList<>();
            for (Directions d : Directions.values()) {
                Cell n = neighbor(current, d);
                if (n != null && !n.visited) neighbors.add(n);
            }
            if (neighbors.isEmpty()) {
                // dead end, backtrack
                path.pop();
                continue;
            }
            // Weighted choice: prefer those closer to target and prefer continuing direction (previous values)
            Cell prev = path.size() >= 2 ? path.get(path.size() - 2) : null;
            int totalWeight = 0;
            int[] weights = new int[neighbors.size()];
            int continuationFactor = 4; // previous value
            for (int i = 0; i < neighbors.size(); i++) {
                Cell cand = neighbors.get(i);
                int candDist = Math.abs(cand.col - target.col) + Math.abs(cand.row - target.row);
                int maxDist = cols + rows;
                int base = Math.max(1, maxDist - candDist);
                if (prev != null) {
                    int pdx = current.col - prev.col;
                    int pdy = current.row - prev.row;
                    int cdx = cand.col - current.col;
                    int cdy = cand.row - current.row;
                    if (pdx == cdx && pdy == cdy) base *= continuationFactor;
                }
                int weight = base + rand.nextInt(3); // previous randomness
                weights[i] = Math.max(1, weight);
                totalWeight += weights[i];
            }
            int r = totalWeight == 0 ? 0 : rand.nextInt(totalWeight);
            int acc = 0;
            Cell chosen = neighbors.get(0);
            for (int i = 0; i < neighbors.size(); i++) {
                acc += weights[i];
                if (r < acc) { chosen = neighbors.get(i); break; }
            }
            chosen.visited = true;
            path.push(chosen);
        }
        // if we exit the loop without finding the target, clear onPath (no valid path)
        for (int c = 0; c < cols; c++) for (int r = 0; r < rows; r++) cells[c][r].onPath = false;
    }

    public void generateBombs() {
        // Clear previous bombs
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                cells[c][r].hasBomb = false;
                cells[c][r].bombExploded = false;
            }
        }
        
        // Collect all cells on path (excluding start and finish)
        List<Cell> pathCells = new ArrayList<>();
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                Cell cell = cells[c][r];
                if (cell.onPath && cell != start && cell != finish) {
                    pathCells.add(cell);
                }
            }
        }
        
        if (pathCells.isEmpty()) return;
        
        // Generate 3-4 bombs randomly
        int bombCount = 3 + rand.nextInt(2); // 3 or 4
        bombCount = Math.min(bombCount, pathCells.size());
        
        Collections.shuffle(pathCells, rand);
        for (int i = 0; i < bombCount; i++) {
            pathCells.get(i).hasBomb = true;
        }
    }
}
