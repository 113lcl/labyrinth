package org.example;

import javax.swing.*;
import java.awt.*;

public class MazePanel extends JPanel {
    public Maze maze;
    private int cellSize = 40;
    private int padding = 20;
    private int clickTolerance = 10;

    public MazePanel(int cols, int rows) {
        setPreferredSize(new Dimension(padding * 2 + cols * cellSize, padding * 2 + rows * cellSize));
        maze = new Maze(cols, rows);
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    public void generateMaze() {
        maze.generateDFS(0, 0);
        maze.generateBombs();
        repaint();
    }

    private void handleClick(int mx, int my) {
        int col = (mx - padding) / cellSize;
        int row = (my - padding) / cellSize;
        if (col < 0 || col >= maze.cols || row < 0 || row >= maze.rows) return;
        
        // Check if clicked on a bomb
        Cell clickedCell = maze.cells[col][row];
        if (clickedCell.hasBomb && !clickedCell.bombExploded) {
            clickedCell.bombExploded = true;
            repaint();
            return;
        }
        int localX = mx - (padding + col * cellSize);
        int localY = my - (padding + row * cellSize);
        DirectionHit dh = null;
        int tol = 10;
        if (localY <= tol) dh = new DirectionHit(col, row, Directions.North);
        else if (localX >= cellSize - tol) dh = new DirectionHit(col, row, Directions.East);
        else if (localY >= cellSize - tol) dh = new DirectionHit(col, row, Directions.South);
        else if (localX <= tol) dh = new DirectionHit(col, row, Directions.West);
        else return;
        Cell c = maze.cells[dh.col][dh.row];
        Cell n = maze.neighbor(c, dh.dir);
        if (n == null) return;
        boolean currentlyOpen = c.hasDoor(dh.dir);
        if (currentlyOpen) {
            c.setDoor(dh.dir, false);
            n.setDoor(opposite(dh.dir), false);
        } else {
            // open only if both cells will not exceed 2 open doors
            if (c.countOpenDoors() >= 2 || n.countOpenDoors() >= 2) return;
            c.setDoor(dh.dir, true);
            n.setDoor(opposite(dh.dir), true);
        }
        repaint();
    }

    private static class DirectionHit { int col, row; Directions dir; DirectionHit(int c,int r,Directions d){col=c;row=r;dir=d;} }

    private Directions opposite(Directions d) {
        switch (d) {
            case North: return Directions.South;
            case South: return Directions.North;
            case East: return Directions.West;
            default: return Directions.East;
        }
    }

    // Пока клики по дверям не используются; генерация создаёт единую линию

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (maze == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        for (int c = 0; c < maze.cols; c++) {
            for (int r = 0; r < maze.rows; r++) {
                int x = padding + c * cellSize;
                int y = padding + r * cellSize;
                Cell cell = maze.cells[c][r];
                if (cell.onPath) {
                    // Black if bomb exploded, blue otherwise
                    if (cell.bombExploded) {
                        g2.setColor(Color.BLACK);
                    } else {
                        g2.setColor(new Color(100, 150, 255));
                    }
                    g2.fillRect(x + 1, y + 1, cellSize - 1, cellSize - 1);
                }
                if (cell == maze.start) {
                    g2.setColor(new Color(200, 255, 200));
                    g2.fillRect(x + 1, y + 1, cellSize - 1, cellSize - 1);
                } else if (cell == maze.finish) {
                    g2.setColor(new Color(255, 220, 180));
                    g2.fillRect(x + 1, y + 1, cellSize - 1, cellSize - 1);
                }
                Color wallColor = cell.onPath ? Color.BLACK : new Color(0, 0, 0, 60);
                float strokeW = cell.onPath ? 3f : 1f;
                g2.setColor(wallColor);
                g2.setStroke(new BasicStroke(strokeW));
                g2.drawLine(x, y, x + cellSize, y);
                g2.drawLine(x + cellSize, y, x + cellSize, y + cellSize);
                g2.drawLine(x, y + cellSize, x + cellSize, y + cellSize);
                g2.drawLine(x, y, x, y + cellSize);

                int seg = cellSize / 3;
                g2.setStroke(new BasicStroke(6));
                if (cell.onPath) {
                    if (cell.hasInitialDoor(Directions.North)) {
                        g2.setColor(cell.hasDoor(Directions.North) ? Color.GREEN : Color.RED);
                        g2.drawLine(x + seg, y, x + seg * 2, y);
                    }
                    if (cell.hasInitialDoor(Directions.East)) {
                        g2.setColor(cell.hasDoor(Directions.East) ? Color.GREEN : Color.RED);
                        g2.drawLine(x + cellSize, y + seg, x + cellSize, y + seg * 2);
                    }
                    if (cell.hasInitialDoor(Directions.South)) {
                        g2.setColor(cell.hasDoor(Directions.South) ? Color.GREEN : Color.RED);
                        g2.drawLine(x + seg, y + cellSize, x + seg * 2, y + cellSize);
                    }
                    if (cell.hasInitialDoor(Directions.West)) {
                        g2.setColor(cell.hasDoor(Directions.West) ? Color.GREEN : Color.RED);
                        g2.drawLine(x, y + seg, x, y + seg * 2);
                    }
                }
                
                // Draw bomb if present and not exploded
                if (cell.hasBomb && !cell.bombExploded) {
                    g2.setColor(Color.RED);
                    int bombSize = cellSize / 3;
                    int bombX = x + cellSize / 2 - bombSize / 2;
                    int bombY = y + cellSize / 2 - bombSize / 2;
                    g2.fillOval(bombX, bombY, bombSize, bombSize);
                    // Draw fuse
                    g2.setStroke(new BasicStroke(2));
                    g2.drawLine(bombX + bombSize / 2, bombY, bombX + bombSize / 2, bombY - bombSize / 3);
                }
            }
        }
    }
}
