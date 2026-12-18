/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph<>();
    }

    /*
     * Testing ConcreteEdgesGraph...
     */

    // Testing strategy for ConcreteEdgesGraph.toString()
    //   graph: empty, vertices but no edges, vertices and edges
    //   insertion order: sorted already, not sorted (output must still be sorted)
    //   edges: one, several from the same source (sorted by target), self-loop
    //   after an edge is updated or removed, after a vertex is removed

    // covers: empty graph
    @Test
    public void testToStringEmpty() {
        assertEquals("vertices: []\nedges: []", emptyInstance().toString());
    }

    // covers: vertices but no edges, not inserted in sorted order
    @Test
    public void testToStringVerticesOnly() {
        Graph<String> graph = emptyInstance();
        graph.add("c");
        graph.add("a");
        graph.add("b");
        assertEquals("vertices: [a, b, c]\nedges: []", graph.toString());
    }

    // covers: several edges inserted out of order, edges from one source, self-loop
    @Test
    public void testToStringVerticesAndEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("b", "c", 2);
        graph.set("a", "c", 7);
        graph.set("a", "b", 5);
        graph.set("c", "c", 1);
        assertEquals("vertices: [a, b, c]\n"
                + "edges: [a -> b (5), a -> c (7), b -> c (2), c -> c (1)]",
                graph.toString());
    }

    // covers: after an update, an edge removal, and a vertex removal
    @Test
    public void testToStringAfterChanges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        graph.set("b", "c", 2);
        graph.set("a", "b", 9);
        graph.set("b", "c", 0);
        graph.add("d");
        graph.remove("c");
        assertEquals("vertices: [a, b, d]\nedges: [a -> b (9)]", graph.toString());
    }

    /*
     * Testing Edge...
     */

    // Testing strategy for Edge
    //   Edge(source, target, weight), getSource(), getTarget(), getWeight()
    //     source, target: distinct, equal (self-loop), empty string
    //     weight: 0, positive, Integer.MAX_VALUE
    //     invalid: null source, null target, negative weight -> IllegalArgumentException
    //   toString()
    //     format "source -> target (weight)", for an ordinary edge and a self-loop

    // covers: distinct endpoints, positive weight
    @Test
    public void testEdgeGetters() {
        Edge<String> edge = new Edge<>("a", "b", 5);
        assertEquals("a", edge.getSource());
        assertEquals("b", edge.getTarget());
        assertEquals(5, edge.getWeight());
    }

    // covers: self-loop, weight 0, empty labels, largest weight
    @Test
    public void testEdgeBoundaryValues() {
        Edge<String> loop = new Edge<>("x", "x", 0);
        assertEquals("x", loop.getSource());
        assertEquals("x", loop.getTarget());
        assertEquals(0, loop.getWeight());

        Edge<String> big = new Edge<>("", "", Integer.MAX_VALUE);
        assertEquals("", big.getSource());
        assertEquals(Integer.MAX_VALUE, big.getWeight());
    }

    // covers: null source
    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge<String>(null, "b", 1);
    }

    // covers: null target
    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge<String>("a", null, 1);
    }

    // covers: negative weight
    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge<>("a", "b", -1);
    }

    // covers: toString of an ordinary edge and a self-loop
    @Test
    public void testEdgeToString() {
        assertEquals("a -> b (5)", new Edge<>("a", "b", 5).toString());
        assertEquals("x -> x (12)", new Edge<>("x", "x", 12).toString());
    }

}
