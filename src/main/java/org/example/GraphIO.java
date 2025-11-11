package org.example;

import java.io.*;
import javax.swing.*;

public class GraphIO {

    public static void saveToFile(Graph graph, File file) {
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println("NODES");
            for (Node n : graph.getNodes()) {
                pw.printf("%s,%d,%d%n", n.getLabel(), n.getX(), n.getY());
            }
            pw.println("EDGES");
            for (Edge e : graph.getEdges()) {
                pw.printf("%s,%s,%d,%b%n", e.getSource().getLabel(), e.getDestination().getLabel(), e.getWeight(), e.isDirected());
            }
            JOptionPane.showMessageDialog(null, "Saved successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Save failed: " + ex.getMessage());
        }
    }

    public static void loadFromFile(Graph graph, File file) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            graph.clear();
            String line;
            boolean readingNodes = false, readingEdges = false;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.equalsIgnoreCase("NODES")) { readingNodes = true; readingEdges = false; continue; }
                if (line.equalsIgnoreCase("EDGES")) { readingNodes = false; readingEdges = true; continue; }

                if (readingNodes && !line.isEmpty()) {
                    String[] parts = line.split(",");
                    if (parts.length >= 3) {
                        String label = parts[0];
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        graph.addNode(new Node(label, x, y));
                    }
                } else if (readingEdges && !line.isEmpty()) {
                    String[] parts = line.split(",");
                    if (parts.length >= 4) {
                        Node a = graph.findNodeByLabel(parts[0]);
                        Node b = graph.findNodeByLabel(parts[1]);
                        int w = Integer.parseInt(parts[2]);
                        boolean d = Boolean.parseBoolean(parts[3]);
                        if (a != null && b != null)
                            graph.addEdge(new Edge(a, b, w, d));
                    }
                }
            }
            JOptionPane.showMessageDialog(null, "Loaded successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Load failed: " + ex.getMessage());
        }
    }
}
