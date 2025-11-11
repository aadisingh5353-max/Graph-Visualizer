package org.example;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;

public class Node {
    private String label;
    private int x, y;
    private boolean visited = false;  // For traversal visualization

    public Node(String label, int x, int y) {
        this.label = label;
        this.x = x;
        this.y = y;
    }

    public String getLabel() { return label; }
    public int getX() { return x; }
    public int getY() { return y; }

    public boolean isVisited() { return visited; }
    public void setVisited(boolean v) { visited = v; }

    /**
     * 🟠 Draws this node as a circle with label text.
     */
    public void draw(Graphics g) {
        int r = 30; // diameter of node circle

        // Node fill color based on visited state
        g.setColor(visited ? Color.GREEN : Color.ORANGE);
        g.fillOval(x - r / 2, y - r / 2, r, r);

        // Node border
        g.setColor(Color.BLACK);
        g.drawOval(x - r / 2, y - r / 2, r, r);

        // Node label centered
        g.setColor(Color.BLACK);
        FontMetrics fm = g.getFontMetrics();
        int labelWidth = fm.stringWidth(label);
        g.drawString(label, x - labelWidth / 2, y + fm.getAscent() / 2 - 2);
    }
}
