/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph<>();
    }

    /*
     * Testing ConcreteVerticesGraph...
     */

    // Testing strategy for ConcreteVerticesGraph.toString()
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
     * Testing Vertex...
     */

    // Testing strategy for Vertex
    //   Vertex(label), getLabel()
    //     label: ordinary, empty string; null -> IllegalArgumentException
    //   getTargets()
    //     targets: none, one, several; result is a copy (changing it does not change the vertex)
    //   setTarget(target, weight)
    //     weight: 0, > 0; negative -> IllegalArgumentException; null target -> IllegalArgumentException
    //     edge to target: absent, present; target = own label (self-loop)
    //     result: 0 (no previous edge), previous weight (updated or removed)
    //   toString()
    //     no targets, several targets inserted out of order (output sorted)

    // covers: ordinary label, no targets
    @Test
    public void testVertexNew() {
        Vertex<String> vertex = new Vertex<>("a");
        assertEquals("a", vertex.getLabel());
        assertEquals(Collections.emptyMap(), vertex.getTargets());
    }

    // covers: empty-string label
    @Test
    public void testVertexEmptyLabel() {
        assertEquals("", new Vertex<>("").getLabel());
    }

    // covers: null label
    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex<String>(null);
    }

    // covers: weight > 0, edge absent then present, several targets, self-loop
    @Test
    public void testVertexSetTargetAddAndUpdate() {
        Vertex<String> vertex = new Vertex<>("a");
        assertEquals(0, vertex.setTarget("b", 5));
        assertEquals(0, vertex.setTarget("a", 1));
        assertEquals("expected previous weight", 5, vertex.setTarget("b", 6));
        Map<String, Integer> expected = new HashMap<>();
        expected.put("b", 6);
        expected.put("a", 1);
        assertEquals(expected, vertex.getTargets());
    }

    // covers: weight = 0, edge present and edge absent
    @Test
    public void testVertexSetTargetZeroRemoves() {
        Vertex<String> vertex = new Vertex<>("a");
        vertex.setTarget("b", 5);
        assertEquals(5, vertex.setTarget("b", 0));
        assertEquals(Collections.emptyMap(), vertex.getTargets());
        assertEquals("removing a missing edge returns 0", 0, vertex.setTarget("c", 0));
        assertEquals(Collections.emptyMap(), vertex.getTargets());
    }

    // covers: negative weight
    @Test(expected = IllegalArgumentException.class)
    public void testVertexSetTargetNegativeWeight() {
        new Vertex<>("a").setTarget("b", -3);
    }

    // covers: null target
    @Test(expected = IllegalArgumentException.class)
    public void testVertexSetTargetNullTarget() {
        new Vertex<String>("a").setTarget(null, 3);
    }

    // covers: getTargets() result is a copy
    @Test
    public void testVertexGetTargetsIsCopy() {
        Vertex<String> vertex = new Vertex<>("a");
        vertex.setTarget("b", 5);
        Map<String, Integer> targets = vertex.getTargets();
        targets.put("z", 1);
        targets.remove("b");
        assertEquals(Collections.singletonMap("b", 5), vertex.getTargets());
    }

    // covers: toString with no targets and with several targets out of order
    @Test
    public void testVertexToString() {
        Vertex<String> vertex = new Vertex<>("a");
        assertEquals("a -> []", vertex.toString());
        vertex.setTarget("c", 2);
        vertex.setTarget("b", 5);
        assertEquals("a -> [b (5), c (2)]", vertex.toString());
    }

}
