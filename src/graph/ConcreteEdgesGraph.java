/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * An implementation of Graph.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex labels are
    //     the strings in vertices, and which has an edge from e.getSource() to
    //     e.getTarget() with weight e.getWeight() for each Edge e in edges
    // Representation invariant:
    //   vertices and edges are not null, and neither contains null
    //   for each e in edges: vertices contains e.getSource() and e.getTarget(),
    //     and e.getWeight() > 0
    //   no two edges in edges have the same (source, target) pair
    // Safety from rep exposure:
    //   both fields are private and final
    //   String labels and Edge objects are immutable, so sharing them is safe
    //   vertices() returns an unmodifiable copy of the vertex set
    //   sources() and targets() build and return new maps
    //   no method returns or accepts the edges list itself

    /** Make an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert vertices != null && edges != null;
        assert !vertices.contains(null);
        Set<String> pairs = new HashSet<>();
        for (Edge edge : edges) {
            assert edge != null;
            assert vertices.contains(edge.getSource()) : "edge source not a vertex: " + edge;
            assert vertices.contains(edge.getTarget()) : "edge target not a vertex: " + edge;
            assert edge.getWeight() > 0 : "edge weight not positive: " + edge;
            // "\0" cannot be confused with label text, so each pair gives one key
            assert pairs.add(edge.getSource() + "\0" + edge.getTarget()) : "duplicate edge: " + edge;
        }
    }
    
    /**
     * Find the edge from source to target.
     * 
     * @return the index of that edge in edges, or -1 if there is none
     */
    private int indexOf(String source, String target) {
        for (int i = 0; i < edges.size(); i++) {
            Edge edge = edges.get(i);
            if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
                return i;
            }
        }
        return -1;
    }
    
    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("vertex labels must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        int index = indexOf(source, target);
        int previous = index < 0 ? 0 : edges.get(index).getWeight();
        if (weight == 0) {
            if (index >= 0) {
                edges.remove(index);
            }
        } else {
            vertices.add(source);
            vertices.add(target);
            Edge edge = new Edge(source, target, weight);
            if (index >= 0) {
                edges.set(index, edge); // Edge is immutable, so replace it
            } else {
                edges.add(edge);
            }
        }
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(edge -> edge.getSource().equals(vertex) || edge.getTarget().equals(vertex));
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getTarget().equals(target)) {
                result.put(edge.getSource(), edge.getWeight());
            }
        }
        return result;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getSource().equals(source)) {
                result.put(edge.getTarget(), edge.getWeight());
            }
        }
        return result;
    }
    
    /**
     * Return a human-readable form of this graph: two lines,
     * {@code "vertices: [a, b, c]"} then {@code "edges: [a -> b (5), b -> c (2)]"},
     * separated by a single {@code '\n'}. Vertex labels are sorted in String
     * order, and edges are sorted by source label, then by target label. Each
     * edge is written as {@code "source -> target (weight)"}.
     * 
     * @return the vertices and weighted edges of this graph, as described above
     */
    @Override public String toString() {
        List<Edge> sorted = new ArrayList<>(edges);
        sorted.sort(Comparator.comparing(Edge::getSource).thenComparing(Edge::getTarget));
        return "vertices: " + new TreeSet<>(vertices) + "\nedges: " + sorted;
    }
    
}

/**
 * An immutable weighted directed edge between two vertices labelled by strings.
 * This class is internal to the rep of ConcreteEdgesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = the edge from the vertex labelled source to
    //     the vertex labelled target, with weight weight
    // Representation invariant:
    //   source and target are not null
    //   weight >= 0
    // Safety from rep exposure:
    //   all fields are private and final
    //   source and target are Strings and weight is an int, all immutable,
    //   so returning them from the getters cannot expose the rep

    /**
     * Make an edge.
     *
     * @param source label of the source vertex, not null
     * @param target label of the target vertex, not null; may equal source
     * @param weight weight of the edge, nonnegative
     * @throws IllegalArgumentException if source or target is null, or weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("edge endpoints must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("edge weight must be nonnegative: " + weight);
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert source != null && target != null;
        assert weight >= 0;
    }

    /** @return the label of the vertex this edge starts at */
    public String getSource() {
        return source;
    }

    /** @return the label of the vertex this edge ends at */
    public String getTarget() {
        return target;
    }

    /** @return the weight of this edge */
    public int getWeight() {
        return weight;
    }

    /**
     * Return this edge as {@code "source -> target (weight)"}, for example
     * {@code "a -> b (5)"}.
     *
     * @return a human-readable form of this edge
     */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }

}
