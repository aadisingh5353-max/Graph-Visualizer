package org.example;

public class App {
    public static void main(String[] args) {
        Graph graph = new Graph();
        Node a = new Node("A", 100, 100);
        Node b = new Node("B", 200, 200);


        graph.addNode(a);
        graph.addNode(b);
        graph.addEdge(new Edge(a, b, 5, false));

        // Example usage to remove warnings:
        graph.getOutgoing(a);
        graph.getIncoming(b);
        Graph.parseEdgesText("A B 5", graph, false);

        System.out.println("Graph setup complete!");
    }
}
