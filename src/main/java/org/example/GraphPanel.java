package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

public class GraphPanel extends JPanel {
    private final Graph graph;
    private final Set<Node> highlightedNodes = new HashSet<>();
    private final Set<Edge> highlightedEdges = new HashSet<>();
    private boolean darkTheme = false;
    private Point lastMouse = null;
    private Node draggedNode = null;

    public GraphPanel(Graph graph) {
        this.graph = graph;
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);

        // ---- Mouse controls for node movement ----
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                for (Node n : graph.getNodes()) {
                    int dx = e.getX() - n.getX();
                    int dy = e.getY() - n.getY();
                    if (Math.sqrt(dx * dx + dy * dy) <= 15) {
                        draggedNode = n;
                        lastMouse = e.getPoint();
                        break;
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedNode = null;
                lastMouse = null;
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedNode != null && lastMouse != null) {
                    int dx = e.getX() - lastMouse.x;
                    int dy = e.getY() - lastMouse.y;

                    // Move node (simulate setX/setY)
                    moveNode(draggedNode, dx, dy);

                    lastMouse = e.getPoint();
                    repaint();
                }
            }
        });
    }

    // ---- Simulated node movement (no need for setX/setY) ----
    private void moveNode(Node node, int dx, int dy) {
        try {
            java.lang.reflect.Field xField = node.getClass().getDeclaredField("x");
            java.lang.reflect.Field yField = node.getClass().getDeclaredField("y");
            xField.setAccessible(true);
            yField.setAccessible(true);
            int x = (int) xField.get(node);
            int y = (int) yField.get(node);
            xField.set(node, x + dx);
            yField.set(node, y + dy);
        } catch (Exception ignored) {
        }
    }

    // ---- Highlighting methods ----
    public void highlightNode(Node node) {
        highlightedNodes.add(node);
        repaint();
    }

    public void highlightEdge(Edge edge) {
        highlightedEdges.add(edge);
        repaint();
    }

    public void clearHighlights() {
        highlightedNodes.clear();
        highlightedEdges.clear();
        repaint();
    }

    // ---- Drawing Logic ----
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(2));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw edges
        for (Edge e : graph.getEdges()) {
            Node src = e.getSource();
            Node dst = e.getDestination();

            int x1 = src.getX();
            int y1 = src.getY();
            int x2 = dst.getX();
            int y2 = dst.getY();

            if (highlightedEdges.contains(e)) {
                g2.setColor(Color.RED);
            } else {
                g2.setColor(darkTheme ? Color.LIGHT_GRAY : Color.GRAY);
            }

            g2.drawLine(x1, y1, x2, y2);

            // Draw weight safely (avoid overlap)
            String w = String.valueOf(e.getWeight());
            int mx = (x1 + x2) / 2;
            int my = (y1 + y2) / 2 - 5;
            g2.setColor(darkTheme ? Color.WHITE : Color.BLACK);
            g2.fillRoundRect(mx - 10, my - 12, 25, 16, 5, 5);
            g2.setColor(Color.BLUE);
            g2.drawString(w, mx - 3, my);
        }

        // Draw nodes
        for (Node n : graph.getNodes()) {
            int x = n.getX();
            int y = n.getY();

            if (highlightedNodes.contains(n)) {
                g2.setColor(new Color(255, 180, 0)); // orange
            } else if (n.isVisited()) {
                g2.setColor(new Color(0, 200, 0)); // green
            } else {
                g2.setColor(new Color(70, 130, 180)); // blue
            }

            g2.fillOval(x - 15, y - 15, 30, 30);
            g2.setColor(Color.BLACK);
            g2.drawOval(x - 15, y - 15, 30, 30);
            g2.drawString(n.getLabel(), x - 5, y + 5);
        }
    }

    // ---- Theme toggle ----
    public void toggleTheme() {
        darkTheme = !darkTheme;
        setBackground(darkTheme ? Color.DARK_GRAY : new Color(250, 250, 255));
        repaint();
    }
}
