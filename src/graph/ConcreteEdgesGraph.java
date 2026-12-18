/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph, which stores the graph as a set of vertex labels
 * and a list of edges.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph<L> implements Graph<L> {

    private final Set<L> vertices = new HashSet<>();
    private final List<Edge<L>> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex labels are
    //     the labels in vertices, and which has an edge from e.getSource() to
    //     e.getTarget() with weight e.getWeight() for each Edge e in edges
    // Representation invariant:
    //   vertices and edges are not null, and neither contains null
    //   for each e in edges: vertices contains e.getSource() and e.getTarget(),
    //     and e.getWeight() > 0
    //   no two edges in edges have the same (source, target) pair
    // Safety from rep exposure:
    //   both fields are private and final
    //   labels of type L are immutable (required by Graph) and Edge objects are
    //     immutable, so sharing them with clients is safe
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
        Set<List<L>> pairs = new HashSet<>();
        for (Edge<L> edge : edges) {
            assert edge != null;
            assert vertices.contains(edge.getSource()) : "edge source not a vertex: " + edge;
            assert vertices.contains(edge.getTarget()) : "edge target not a vertex: " + edge;
            assert edge.getWeight() > 0 : "edge weight not positive: " + edge;
            assert pairs.add(Arrays.asList(edge.getSource(), edge.getTarget())) : "duplicate edge: " + edge;
        }
    }
    
    /**
     * Find the edge from source to target.
     * 
     * @return the index of that edge in edges, or -1 if there is none
     */
    private int indexOf(L source, L target) {
        for (int i = 0; i < edges.size(); i++) {
            Edge<L> edge = edges.get(i);
            if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
                return i;
            }
        }
        return -1;
    }
    
    @Override public boolean add(L vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    @Override public int set(L source, L target, int weight) {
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
            Edge<L> edge = new Edge<>(source, target, weight);
            if (index >= 0) {
                edges.set(index, edge); // Edge is immutable, so replace it
            } else {
                edges.add(edge);
            }
        }
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(L vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(edge -> edge.getSource().equals(vertex) || edge.getTarget().equals(vertex));
        checkRep();
        return true;
    }
    
    @Override public Set<L> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    @Override public Map<L, Integer> sources(L target) {
        Map<L, Integer> result = new HashMap<>();
        for (Edge<L> edge : edges) {
            if (edge.getTarget().equals(target)) {
                result.put(edge.getSource(), edge.getWeight());
            }
        }
        return result;
    }
    
    @Override public Map<L, Integer> targets(L source) {
        Map<L, Integer> result = new HashMap<>();
        for (Edge<L> edge : edges) {
            if (edge.getSource().equals(source)) {
                result.put(edge.getTarget(), edge.getWeight());
            }
        }
        return result;
    }
    
    /**
     * Return a human-readable form of this graph: two lines,
     * {@code "vertices: [a, b, c]"} then {@code "edges: [a -> b (5), b -> c (2)]"},
     * separated by a single {@code '\n'}. Labels are written with their own
     * toString() and sorted by that text; edges are sorted by source label,
     * then by target label. Each edge is written as
     * {@code "source -> target (weight)"}.
     * 
     * @return the vertices and weighted edges of this graph, as described above
     */
    @Override public String toString() {
        List<String> labels = new ArrayList<>();
        for (L vertex : vertices) {
            labels.add(String.valueOf(vertex));
        }
        Collections.sort(labels);
        List<Edge<L>> sorted = new ArrayList<>(edges);
        sorted.sort(Comparator.comparing((Edge<L> edge) -> String.valueOf(edge.getSource()))
                .thenComparing(edge -> String.valueOf(edge.getTarget())));
        return "vertices: " + labels + "\nedges: " + sorted;
    }
    
}

/**
 * An immutable weighted directed edge between two vertices with labels of an
 * immutable type L.
 * This class is internal to the rep of ConcreteEdgesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge<L> {

    private final L source;
    private final L target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = the edge from the vertex labelled source to
    //     the vertex labelled target, with weight weight
    // Representation invariant:
    //   source and target are not null
    //   weight >= 0
    // Safety from rep exposure:
    //   all fields are private and final
    //   source and target have an immutable label type L and weight is an
    //   int, so returning them from the getters cannot expose the rep

    /**
     * Make an edge.
     *
     * @param source label of the source vertex, not null
     * @param target label of the target vertex, not null; may equal source
     * @param weight weight of the edge, nonnegative
     * @throws IllegalArgumentException if source or target is null, or weight is negative
     */
    public Edge(L source, L target, int weight) {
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
    public L getSource() {
        return source;
    }

    /** @return the label of the vertex this edge ends at */
    public L getTarget() {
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
