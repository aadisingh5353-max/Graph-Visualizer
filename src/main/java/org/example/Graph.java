package org.example;

import java.util.ArrayList;
import java.util.List;

public class Graph {

    private final List<Node> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private boolean directed = true; // configurable graph type

    public Graph() {}

    public Graph(boolean directed) {
        this.directed = directed;
    }

    public void addNode(Node node) {
        if (!nodes.contains(node)) nodes.add(node);
    }

    public void addEdge(Edge e) {
        if (!edges.contains(e)) edges.add(e);
    }

    public void addEdge(Node source, Node destination, int weight) {
        Edge e = new Edge(source, destination, weight, directed);
        addEdge(e);
    }

    public List<Node> getNodes() { return nodes; }

    public List<Edge> getEdges() { return edges; }

    public boolean isDirected() { return directed; }

    public void setDirected(boolean directed) { this.directed = directed; }

    public void clear() {
        nodes.clear();
        edges.clear();
    }

    public Node findNodeByLabel(String label) {
        for (Node n : nodes)
            if (n.getLabel().equalsIgnoreCase(label))
                return n;
        return null;
    }

    public List<Edge> getOutgoing(Node node) {
        List<Edge> out = new ArrayList<>();
        for (Edge e : edges)
            if (e.getSource() == node)
                out.add(e);
        return out;
    }

    public List<Edge> getIncoming(Node node) {
        List<Edge> in = new ArrayList<>();
        for (Edge e : edges)
            if (e.getDestination() == node)
                in.add(e);
        return in;
    }

    public void clearVisited() {
        for (Node n : nodes) n.setVisited(false);
    }

    public static void parseEdgesText(String text, Graph graph, boolean directed) {
        String[] parts = text.split("[,\\n]+");
        for (String p : parts) {
            p = p.trim();
            if (p.isEmpty()) continue;
            try {
                String left = p;
                int weight = 1;
                if (p.contains("=")) {
                    int idx = p.indexOf("=");
                    weight = Integer.parseInt(p.substring(idx + 1).trim());
                    left = p.substring(0, idx).trim();
                }

                String arrow = left.contains("->") ? "->" : (left.contains("-") ? "-" : null);
                if (arrow == null) continue;

                String[] nodes = left.split(arrow);
                if (nodes.length != 2) continue;

                String a = nodes[0].trim();
                String b = nodes[1].trim();

                Node na = graph.findNodeByLabel(a);
                Node nb = graph.findNodeByLabel(b);
                if (na != null && nb != null) {
                    graph.addEdge(new Edge(na, nb, weight, directed));
                }
            } catch (Exception ignored) {}
        }
    }

    /** Removes node and its connected edges */
    public void removeNode(Node node) {
        edges.removeIf(e -> e.getSource() == node || e.getDestination() == node);
        nodes.remove(node);
    }

    /** Removes a specific edge */
    public void removeEdge(Edge edge) {
        edges.remove(edge);
    }
}
