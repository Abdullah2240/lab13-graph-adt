/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        throw new RuntimeException("not implemented");
    }

    @Override public boolean add(String vertex) {
        throw new RuntimeException("not implemented");
    }

    @Override public int set(String source, String target, int weight) {
        throw new RuntimeException("not implemented");
    }

    @Override public boolean remove(String vertex) {
        throw new RuntimeException("not implemented");
    }

    @Override public Set<String> vertices() {
        throw new RuntimeException("not implemented");
    }

    @Override public Map<String, Integer> sources(String target) {
        throw new RuntimeException("not implemented");
    }

    @Override public Map<String, Integer> targets(String source) {
        throw new RuntimeException("not implemented");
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
        throw new RuntimeException("not implemented");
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
        this.source = source;
        this.target = target;
        this.weight = weight;
        throw new RuntimeException("not implemented");
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        throw new RuntimeException("not implemented");
    }

    /** @return the label of the vertex this edge starts at */
    public String getSource() {
        throw new RuntimeException("not implemented");
    }

    /** @return the label of the vertex this edge ends at */
    public String getTarget() {
        throw new RuntimeException("not implemented");
    }

    /** @return the weight of this edge */
    public int getWeight() {
        throw new RuntimeException("not implemented");
    }

    /**
     * Return this edge as {@code "source -> target (weight)"}, for example
     * {@code "a -> b (5)"}.
     *
     * @return a human-readable form of this edge
     */
    @Override public String toString() {
        throw new RuntimeException("not implemented");
    }

}
