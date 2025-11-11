import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

public class GraphVisualizer extends JFrame {
    // Graph components
    private Map<String, Node> nodes = new HashMap<>();
    private List<Edge> edges = new ArrayList<>();
    private String startNode, targetNode;
    private JTextArea adjacencyListArea, stepsArea;
    private GraphPanel graphPanel;
    private JSlider speedSlider;
    private JCheckBox stepByStepCheck;
    private JButton runButton;
    private Timer animationTimer;
    private int animationDelay = 400; // ms

    // Dijkstra's state
    private Map<String, Integer> distances = new HashMap<>();
    private Map<String, String> previous = new HashMap<>();
    private PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.distance));
    private Set<String> visited = new HashSet<>();
    private List<String> steps = new ArrayList<>();
    private int stepIndex = 0;

    public GraphVisualizer() {
        setTitle("Interactive Graph Algorithm Visualizer");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(6, 2));
        inputPanel.add(new JLabel("Number of Vertices (A-E):"));
        JTextField verticesField = new JTextField("5");
        inputPanel.add(verticesField);
        inputPanel.add(new JLabel("Edges (e.g., A-B=4, C->D=2):"));
        JTextField edgesField = new JTextField("A-B=4, B-C=2, C-D=1, D-E=3");
        inputPanel.add(edgesField);
        inputPanel.add(new JLabel("Starting Node:"));
        JTextField startField = new JTextField("A");
        inputPanel.add(startField);
        inputPanel.add(new JLabel("Target Node:"));
        JTextField targetField = new JTextField("E");
        inputPanel.add(targetField);
        JButton defineButton = new JButton("Define Graph");
        inputPanel.add(defineButton);
        inputPanel.add(new JLabel()); // Spacer

        // Adjacency list
        adjacencyListArea = new JTextArea(5, 20);
        adjacencyListArea.setEditable(false);
        JScrollPane adjScroll = new JScrollPane(adjacencyListArea);
        inputPanel.add(new JLabel("Adjacency List:"));
        inputPanel.add(adjScroll);

        add(inputPanel, BorderLayout.NORTH);

        // Graph panel
        graphPanel = new GraphPanel();
        add(graphPanel, BorderLayout.CENTER);

        // Control panel
        JPanel controlPanel = new JPanel(new GridLayout(4, 2));
        controlPanel.add(new JLabel("Animation Speed (ms):"));
        speedSlider = new JSlider(100, 2000, 400);
        speedSlider.addChangeListener(e -> animationDelay = speedSlider.getValue());
        controlPanel.add(speedSlider);
        stepByStepCheck = new JCheckBox("Manual Step-by-Step Mode");
        controlPanel.add(stepByStepCheck);
        runButton = new JButton("Run Dijkstra");
        controlPanel.add(runButton);
        JButton stepButton = new JButton("Next Step");
        stepButton.setEnabled(false);
        controlPanel.add(stepButton);
        stepsArea = new JTextArea(10, 20);
        stepsArea.setEditable(false);
        JScrollPane stepsScroll = new JScrollPane(stepsArea);
        controlPanel.add(new JLabel("Algorithm Steps:"));
        controlPanel.add(stepsScroll);

        add(controlPanel, BorderLayout.SOUTH);

        // Event listeners
        defineButton.addActionListener(e -> defineGraph(verticesField.getText(), edgesField.getText(), startField.getText(), targetField.getText()));
        runButton.addActionListener(e -> runDijkstra());
        stepButton.addActionListener(e -> nextStep());

        setVisible(true);
    }

    private void defineGraph(String verticesStr, String edgesStr, String start, String target) {
        nodes.clear();
        edges.clear();
        int numVertices = Integer.parseInt(verticesStr);
        for (int i = 0; i < numVertices; i++) {
            String label = String.valueOf((char) ('A' + i));
            nodes.put(label, new Node(label, 50 + i * 100, 200));
        }
        startNode = start;
        targetNode = target;

        // Parse edges
        String[] edgeParts = edgesStr.split(",");
        for (String part : edgeParts) {
            part = part.trim();
            boolean directed = part.contains("->") || part.contains("→");
            String[] nodesAndWeight = directed ? part.split("->|→") : part.split("-");
            String[] nodePair = nodesAndWeight[0].split("-");
            if (nodePair.length == 2) {
                String from = nodePair[0].trim();
                String to = nodePair[1].trim();
                int weight = Integer.parseInt(nodesAndWeight[1].split("=")[1].trim());
                edges.add(new Edge(from, to, weight, directed));
                if (!directed) {
                    edges.add(new Edge(to, from, weight, false));
                }
            }
        }

        // Build adjacency list
        StringBuilder adjList = new StringBuilder();
        for (String node : nodes.keySet()) {
            adjList.append(node).append(": ");
            List<String> neighbors = new ArrayList<>();
            for (Edge edge : edges) {
                if (edge.from.equals(node)) {
                    neighbors.add(edge.to + "=" + edge.weight);
                }
            }
            adjList.append(String.join(", ", neighbors)).append("\n");
        }
        adjacencyListArea.setText(adjList.toString());
        graphPanel.repaint();
    }

    private void runDijkstra() {
        // Initialize
        distances.clear();
        previous.clear();
        visited.clear();
        pq.clear();
        steps.clear();
        stepIndex = 0;
        for (String node : nodes.keySet()) {
            distances.put(node, Integer.MAX_VALUE);
            previous.put(node, null);
        }
        distances.put(startNode, 0);
        pq.add(new Node(startNode, 0));

        steps.add("Initialized distances: " + distances);
        steps.add("Priority queue: " + pq);

        if (stepByStepCheck.isSelected()) {
            // Manual mode
            stepsArea.setText(String.join("\n", steps));
        } else {
            // Animated mode
            animationTimer = new Timer(animationDelay, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (stepIndex < steps.size()) {
                        stepsArea.append(steps.get(stepIndex) + "\n");
                        graphPanel.repaint();
                        stepIndex++;
                    } else {
                        animationTimer.stop();
                        highlightPath();
                    }
                }
            });
            animationTimer.start();
        }
    }

    private void nextStep() {
        if (stepIndex < steps.size()) {
            stepsArea.append(steps.get(stepIndex) + "\n");
            graphPanel.repaint();
            stepIndex++;
        } else {
            highlightPath();
        }
    }

    private void highlightPath() {
        // Highlight final path
        String current = targetNode;
        while (current != null) {
            nodes.get(current).state = NodeState.FINAL;
            current = previous.get(current);
        }
        graphPanel.repaint();
        stepsArea.append("Shortest distance from " + startNode + " to " + targetNode + ": " + distances.get(targetNode) + "\n");
    }

    // Node class
    static class Node {
        String label;
        int x, y, distance;
        NodeState state = NodeState.UNVISITED;

        Node(String label, int x, int y) {
            this.label = label;
            this.x = x;
            this.y = y;
            this.distance = Integer.MAX_VALUE;
        }

        Node(String label, int distance) {
            this.label = label;
            this.distance = distance;
        }
    }

    enum NodeState { UNVISITED, VISITED, CURRENT, FINAL }

    // Edge class
    static class Edge {
        String from, to;
        int weight;
        boolean directed;
        boolean relaxing = false;
        boolean inPath = false;

        Edge(String from, String to, int weight, boolean directed) {
            this.from = from;
            this.to = to;
            this.weight = weight;
            this.directed = directed;
        }
    }

    // Graph panel for visualization
    class GraphPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw edges
            for (Edge edge : edges) {
                Node n1 = nodes.get(edge.from);
                Node n2 = nodes.get(edge.to);
                if (n1 != null && n2 != null) {
                    g2d.setColor(edge.inPath ? Color.ORANGE : edge.relaxing ? Color.BLUE : Color.BLACK);
                    g2d.drawLine(n1.x, n1.y, n2.x, n2.y);
                    g2d.setColor(Color.BLACK);
                    g2d.drawString(String.valueOf(edge.weight), (n1.x + n2.x) / 2, (n1.y + n2.y) / 2);
                }
            }

            // Draw nodes
            for (Node node : nodes.values()) {
                Color color = Color.GRAY;
                switch (node.state) {
                    case FINAL: color = Color.ORANGE; break;
                    case CURRENT: color = Color.BLUE; break;
                    case VISITED: color = Color.GREEN; break;
                }
                if (node.label.equals(startNode)) color = Color.RED;
                if (node.label.equals(targetNode)) color = Color.ORANGE;

                g2d.setColor(color);
                g2d.fillOval(node.x - 20, node.y - 20, 40, 40);
                g2d.setColor(Color.BLACK);
                g2d.drawOval(node.x - 20, node.y - 20, 40, 40);
                g2d.drawString(node.label, node.x - 5, node.y + 5);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GraphVisualizer::new);
    }
}
