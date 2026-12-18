/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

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
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            assert vertex != null;
            assert labels.add(vertex.getLabel()) : "duplicate label: " + vertex.getLabel();
        }
        for (Vertex vertex : vertices) {
            for (String target : vertex.getTargets().keySet()) {
                assert labels.contains(target) : "edge to missing vertex: " + vertex;
            }
        }
    }
    
    /**
     * Find the vertex with a label.
     * 
     * @return the index of the Vertex labelled label in vertices, or -1 if none
     */
    private int indexOf(String label) {
        for (int i = 0; i < vertices.size(); i++) {
            if (vertices.get(i).getLabel().equals(label)) {
                return i;
            }
        }
        return -1;
    }
    
    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
        if (indexOf(vertex) >= 0) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("vertex labels must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        int index = indexOf(source);
        if (weight == 0) {
            // removing: the graph is not otherwise modified, so add no vertices
            int previous = index < 0 ? 0 : vertices.get(index).setTarget(target, 0);
            checkRep();
            return previous;
        }
        add(source);
        add(target);
        int previous = vertices.get(indexOf(source)).setTarget(target, weight);
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        int index = indexOf(vertex);
        if (index < 0) {
            return false;
        }
        vertices.remove(index);
        for (Vertex other : vertices) {
            other.setTarget(vertex, 0);
        }
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            labels.add(vertex.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex vertex : vertices) {
            Integer weight = vertex.getTargets().get(target);
            if (weight != null) {
                result.put(vertex.getLabel(), weight);
            }
        }
        return result;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        int index = indexOf(source);
        return index < 0 ? new HashMap<>() : vertices.get(index).getTargets();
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
        Map<String, Vertex> byLabel = new TreeMap<>();
        for (Vertex vertex : vertices) {
            byLabel.put(vertex.getLabel(), vertex);
        }
        List<String> edges = new ArrayList<>();
        for (Vertex vertex : byLabel.values()) {
            for (Map.Entry<String, Integer> edge : new TreeMap<>(vertex.getTargets()).entrySet()) {
                edges.add(vertex.getLabel() + " -> " + edge.getKey() + " (" + edge.getValue() + ")");
            }
        }
        return "vertices: " + byLabel.keySet() + "\nedges: " + edges;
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
    private final Map<String, Integer> targets = new HashMap<>();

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
        if (label == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
        this.label = label;
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert label != null && targets != null;
        for (Map.Entry<String, Integer> edge : targets.entrySet()) {
            assert edge.getKey() != null;
            assert edge.getValue() != null && edge.getValue() > 0 : "weight not positive: " + edge;
        }
    }

    /** @return the label of this vertex */
    public String getLabel() {
        return label;
    }

    /**
     * Get the outgoing edges of this vertex.
     *
     * @return a new map from each target label to the (positive) weight of the
     *         edge from this vertex to that target; changing it does not change
     *         this vertex
     */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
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
        if (target == null) {
            throw new IllegalArgumentException("target label must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        Integer previous = weight == 0 ? targets.remove(target) : targets.put(target, weight);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /**
     * Return this vertex as its label followed by its outgoing edges sorted by
     * target label, for example {@code "a -> [b (5), c (2)]"}, or
     * {@code "a -> []"} when it has none.
     *
     * @return a human-readable form of this vertex
     */
    @Override public String toString() {
        List<String> edges = new ArrayList<>();
        for (Map.Entry<String, Integer> edge : new TreeMap<>(targets).entrySet()) {
            edges.add(edge.getKey() + " (" + edge.getValue() + ")");
        }
        return label + " -> " + edges;
    }

}
