/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertex labels are
    //     v.getLabel() for each Vertex v in vertices, and which has an edge from
    //     v.getLabel() to t with weight w for each entry (t, w) in v.getTargets()
    // Representation invariant:
    //   vertices is not null and does not contain null
    //   no two Vertex objects in vertices have the same label
    //   for each v in vertices, every target label of v is the label of some
    //     Vertex in vertices (and each weight is > 0, which Vertex itself checks)
    // Safety from rep exposure:
    //   the field is private and final
    //   Vertex objects are mutable, so no method returns a Vertex or the list;
    //     clients only ever get Strings, Integers, and new collections
    //   vertices() returns an unmodifiable new set of labels
    //   sources() and targets() return new maps (Vertex.getTargets() is a copy)

    /** Make an empty graph. */
    public ConcreteVerticesGraph() {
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
 * A mutable vertex of a weighted directed graph: a string label together with
 * the outgoing edges from this vertex, each given by its target label and its
 * positive weight.
 * This class is internal to the rep of ConcreteVerticesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new java.util.HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = the vertex labelled label, with an outgoing edge to
    //     the vertex labelled t with weight w for each entry (t, w) in targets
    // Representation invariant:
    //   label is not null
    //   targets is not null, has no null keys, and every value is > 0
    // Safety from rep exposure:
    //   both fields are private and final
    //   label is an immutable String
    //   getTargets() returns a new copy of the map, never targets itself

    /**
     * Make a vertex with no outgoing edges.
     *
     * @param label label of the vertex, not null
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        this.label = label;
        throw new RuntimeException("not implemented");
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        throw new RuntimeException("not implemented");
    }

    /** @return the label of this vertex */
    public String getLabel() {
        throw new RuntimeException("not implemented");
    }

    /**
     * Get the outgoing edges of this vertex.
     *
     * @return a new map from each target label to the (positive) weight of the
     *         edge from this vertex to that target; changing it does not change
     *         this vertex
     */
    public Map<String, Integer> getTargets() {
        throw new RuntimeException("not implemented");
    }

    /**
     * Add, change, or remove the outgoing edge from this vertex to target.
     * If weight is positive, the edge is added or its weight is changed;
     * if weight is zero, the edge is removed if it exists.
     *
     * @param target label of the target vertex, not null; may equal this label
     * @param weight new weight of the edge, nonnegative
     * @return the previous weight of the edge, or 0 if there was no such edge
     * @throws IllegalArgumentException if target is null or weight is negative
     */
    public int setTarget(String target, int weight) {
        throw new RuntimeException("not implemented");
    }

    /**
     * Return this vertex as its label followed by its outgoing edges sorted by
     * target label, for example {@code "a -> [b (5), c (2)]"}, or
     * {@code "a -> []"} when it has none.
     *
     * @return a human-readable form of this vertex
     */
    @Override public String toString() {
        throw new RuntimeException("not implemented");
    }

}
