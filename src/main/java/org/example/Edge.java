package org.example;

import java.awt.Color;
import java.awt.Graphics;

public class Edge {
    private final Node source;
    private final Node destination;
    private final int weight;
    private final boolean directed;

    public Edge(Node source, Node destination, int weight, boolean directed) {
        this.source = source;
        this.destination = destination;
        this.weight = weight;
        this.directed = directed;
    }

    public Node getSource() { return source; }
    public Node getDestination() { return destination; }
    public int getWeight() { return weight; }
    public boolean isDirected() { return directed; }

    /**
     * 🖊️ Draws the edge between two nodes with its weight.
     */
    public void draw(Graphics g) {
        int x1 = source.getX();
        int y1 = source.getY();
        int x2 = destination.getX();
        int y2 = destination.getY();

        // Draw line
        g.setColor(Color.BLACK);
        g.drawLine(x1, y1, x2, y2);

        // Draw weight label near midpoint
        int midX = (x1 + x2) / 2;
        int midY = (y1 + y2) / 2;
        g.setColor(Color.BLUE);
        g.drawString(String.valueOf(weight), midX, midY);

        // Draw arrow for directed edge
        if (directed) {
            double angle = Math.atan2(y2 - y1, x2 - x1);
            int arrowSize = 10;
            int xArrow1 = (int) (x2 - arrowSize * Math.cos(angle - Math.PI / 6));
            int yArrow1 = (int) (y2 - arrowSize * Math.sin(angle - Math.PI / 6));
            int xArrow2 = (int) (x2 - arrowSize * Math.cos(angle + Math.PI / 6));
            int yArrow2 = (int) (y2 - arrowSize * Math.sin(angle + Math.PI / 6));

            g.drawLine(x2, y2, xArrow1, yArrow1);
            g.drawLine(x2, y2, xArrow2, yArrow2);
        }
    }
}
