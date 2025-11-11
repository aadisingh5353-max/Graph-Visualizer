package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class Visualizer extends JFrame {

    private final Graph graph = new Graph(true);
    private final CanvasPanel canvas = new CanvasPanel();
    private final JComboBox<String> startNodeBox = new JComboBox<>();
    private final JComboBox<String> endNodeBox = new JComboBox<>();
    private final JLabel statusLabel = new JLabel("Ready");

    private boolean darkTheme = false;

    public Visualizer() {
        setTitle("Graph Visualizer - BFS, DFS, Dijkstra");
        setSize(950, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Control Panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton addNodeBtn = new JButton("Add Node");
        JButton deleteNodeBtn = new JButton("Delete Node");
        JButton addEdgeBtn = new JButton("Add Weighted Edge");
        JButton bfsBtn = new JButton("BFS");
        JButton dfsBtn = new JButton("DFS");
        JButton dijkstraBtn = new JButton("Dijkstra");
        JButton clearBtn = new JButton("Clear Graph");
        JButton themeBtn = new JButton("Toggle Theme");

        controlPanel.add(addNodeBtn);
        controlPanel.add(deleteNodeBtn);
        controlPanel.add(addEdgeBtn);
        controlPanel.add(new JLabel("Start:"));
        controlPanel.add(startNodeBox);
        controlPanel.add(new JLabel("End:"));
        controlPanel.add(endNodeBox);
        controlPanel.add(bfsBtn);
        controlPanel.add(dfsBtn);
        controlPanel.add(dijkstraBtn);
        controlPanel.add(clearBtn);
        controlPanel.add(themeBtn);

        add(controlPanel, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        // Event listeners
        addNodeBtn.addActionListener(e -> addNode());
        deleteNodeBtn.addActionListener(e -> deleteNode());
        addEdgeBtn.addActionListener(e -> addEdge());
        clearBtn.addActionListener(e -> clearGraph());
        themeBtn.addActionListener(e -> toggleTheme());
        bfsBtn.addActionListener(e -> runBFS());
        dfsBtn.addActionListener(e -> runDFS());
        dijkstraBtn.addActionListener(e -> runDijkstra());
    }

    // ---- Node & Edge Management ----

    private void addNode() {
        String label = JOptionPane.showInputDialog(this, "Enter node label:");
        if (label == null || label.trim().isEmpty()) return;

        int x = new Random().nextInt(canvas.getWidth() - 60) + 30;
        int y = new Random().nextInt(canvas.getHeight() - 100) + 60;

        Node node = new Node(label.trim(), x, y);
        if (graph.findNodeByLabel(label) != null) {
            setStatus("Node already exists.");
            return;
        }
        graph.addNode(node);
        startNodeBox.addItem(label);
        endNodeBox.addItem(label);
        setStatus("Added node: " + label);
        canvas.repaint();
    }

    private void deleteNode() {
        if (graph.getNodes().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No nodes to delete!");
            return;
        }

        String[] nodeArray = graph.getNodes().stream()
                .map(Node::getLabel)
                .toArray(String[]::new);

        String toDelete = (String) JOptionPane.showInputDialog(
                this, "Select node to delete:", "Delete Node",
                JOptionPane.PLAIN_MESSAGE, null, nodeArray, nodeArray[0]);

        if (toDelete != null) {
            Node target = graph.findNodeByLabel(toDelete);
            graph.removeNode(target);
            startNodeBox.removeItem(toDelete);
            endNodeBox.removeItem(toDelete);
            setStatus("Deleted node: " + toDelete);
            canvas.repaint();
        }
    }

    private void addEdge() {
        if (graph.getNodes().size() < 2) {
            JOptionPane.showMessageDialog(this, "Add at least two nodes first.");
            return;
        }

        String from = (String) JOptionPane.showInputDialog(this, "From node:", "Add Edge",
                JOptionPane.PLAIN_MESSAGE, null,
                graph.getNodes().stream().map(Node::getLabel).toArray(), null);

        String to = (String) JOptionPane.showInputDialog(this, "To node:", "Add Edge",
                JOptionPane.PLAIN_MESSAGE, null,
                graph.getNodes().stream().map(Node::getLabel).toArray(), null);

        String weightStr = JOptionPane.showInputDialog(this, "Enter edge weight:", "1");
        int weight = 1;
        try {
            weight = Integer.parseInt(weightStr);
        } catch (Exception ignored) {}

        Node n1 = graph.findNodeByLabel(from);
        Node n2 = graph.findNodeByLabel(to);
        if (n1 != null && n2 != null) {
            graph.addEdge(n1, n2, weight);
            setStatus("Added edge: " + from + " → " + to + " (" + weight + ")");
            canvas.repaint();
        }
    }

    private void clearGraph() {
        graph.clear();
        startNodeBox.removeAllItems();
        endNodeBox.removeAllItems();
        setStatus("Graph cleared.");
        canvas.repaint();
    }

    private void toggleTheme() {
        darkTheme = !darkTheme;
        canvas.repaint();
    }

    // ---- BFS / DFS / Dijkstra Algorithms ----

    private void runBFS() {
        String startLabel = (String) startNodeBox.getSelectedItem();
        if (startLabel == null) return;
        Node start = graph.findNodeByLabel(startLabel);

        if (start == null) return;
        setStatus("Running BFS from " + startLabel);

        graph.clearVisited();
        Queue<Node> queue = new LinkedList<>();
        queue.add(start);
        start.setVisited(true);

        new Thread(() -> {
            try {
                while (!queue.isEmpty()) {
                    Node current = queue.poll();
                    canvas.repaint();
                    Thread.sleep(600);
                    for (Edge e : graph.getOutgoing(current)) {
                        Node next = e.getDestination();
                        if (!next.isVisited()) {
                            next.setVisited(true);
                            queue.add(next);
                            canvas.repaint();
                            Thread.sleep(400);
                        }
                    }
                }
                setStatus("BFS completed.");
            } catch (InterruptedException ignored) {}
        }).start();
    }

    private void runDFS() {
        String startLabel = (String) startNodeBox.getSelectedItem();
        if (startLabel == null) return;
        Node start = graph.findNodeByLabel(startLabel);

        setStatus("Running DFS from " + startLabel);
        graph.clearVisited();

        new Thread(() -> {
            try {
                dfsHelper(start);
                setStatus("DFS completed.");
            } catch (InterruptedException ignored) {}
        }).start();
    }

    private void dfsHelper(Node node) throws InterruptedException {
        node.setVisited(true);
        canvas.repaint();
        Thread.sleep(600);
        for (Edge e : graph.getOutgoing(node)) {
            Node next = e.getDestination();
            if (!next.isVisited()) {
                dfsHelper(next);
            }
        }
    }

    private void runDijkstra() {
        String startLabel = (String) startNodeBox.getSelectedItem();
        if (startLabel == null) return;

        Node start = graph.findNodeByLabel(startLabel);
        Map<Node, Integer> dist = new HashMap<>();
        Map<Node, Node> prev = new HashMap<>();

        for (Node n : graph.getNodes()) {
            dist.put(n, Integer.MAX_VALUE);
            prev.put(n, null);
        }
        dist.put(start, 0);

        Set<Node> visited = new HashSet<>();

        new Thread(() -> {
            try {
                while (visited.size() < graph.getNodes().size()) {
                    Node u = dist.entrySet().stream()
                            .filter(e -> !visited.contains(e.getKey()))
                            .min(Comparator.comparingInt(Map.Entry::getValue))
                            .map(Map.Entry::getKey)
                            .orElse(null);
                    if (u == null) break;

                    visited.add(u);
                    u.setVisited(true);
                    canvas.repaint();
                    Thread.sleep(600);

                    for (Edge e : graph.getOutgoing(u)) {
                        Node v = e.getDestination();
                        if (!visited.contains(v)) {
                            int alt = dist.get(u) + e.getWeight();
                            if (alt < dist.get(v)) {
                                dist.put(v, alt);
                                prev.put(v, u);
                            }
                        }
                    }
                }
                setStatus("Dijkstra completed.");
            } catch (InterruptedException ignored) {}
        }).start();
    }

    // ---- Canvas ----
    class CanvasPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            setBackground(darkTheme ? Color.DARK_GRAY : Color.WHITE);

            for (Edge e : graph.getEdges()) e.draw(g);
            for (Node n : graph.getNodes()) n.draw(g);
        }
    }

    private void setStatus(String msg) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(msg));
    }

    // ---- Main ----
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Visualizer().setVisible(true));
    }
}
