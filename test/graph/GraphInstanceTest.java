/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //
    //   add(vertex)
    //     graph: empty, non-empty
    //     vertex: not in graph, already in graph (added by add, or added by set)
    //     result: true (graph gains the vertex), false (graph unchanged)
    //
    //   set(source, target, weight)
    //     weight: 0, > 0
    //     edge source->target: absent, present
    //     source, target: both in graph, one or both not in graph, source = target (self-loop)
    //     result: 0 (no previous edge), previous weight (edge updated or removed)
    //     weight = 0 and no edge: graph not modified, no vertices added
    //     direction matters: source->target is a different edge from target->source
    //
    //   remove(vertex)
    //     vertex: not in graph, in graph
    //     vertex edges: none, outgoing, incoming, self-loop
    //     other vertices and edges not touching the vertex: kept
    //     result: true, false (graph unchanged)
    //
    //   vertices()
    //     graph: empty, one vertex, several vertices
    //     vertices added by add and by set; removed by remove
    //     changing the returned set (if allowed) does not change the graph
    //
    //   sources(target), targets(source)
    //     label: not in graph, in graph with no edges, in graph with edges
    //     number of edges: 0, 1, many
    //     self-loop: appears in both sources and targets of that vertex
    //     after an edge is updated (new weight), removed (set to 0), or its
    //       other endpoint is removed
    //     changing the returned map (if allowed) does not change the graph

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // ---------------------------------------------------------------- add

    // covers: empty graph, vertex not in graph, result true
    @Test
    public void testAddToEmptyGraph() {
        Graph<String> graph = emptyInstance();
        assertTrue("expected true for a new vertex", graph.add("a"));
        assertEquals(Collections.singleton("a"), graph.vertices());
    }

    // covers: non-empty graph, vertex not in graph, result true
    @Test
    public void testAddSeveralVertices() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("a"));
        assertTrue(graph.add("b"));
        assertTrue(graph.add("c"));
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), graph.vertices());
    }

    // covers: vertex already in graph (added by add), result false, graph unchanged
    @Test
    public void testAddDuplicateVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.set("a", "b", 4);
        assertFalse("expected false for a duplicate vertex", graph.add("a"));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
        assertEquals("duplicate add must keep edges",
                Collections.singletonMap("b", 4), graph.targets("a"));
    }

    // covers: vertex already in graph (added by set), result false
    @Test
    public void testAddVertexAlreadyAddedBySet() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        assertFalse(graph.add("b"));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
    }

    // covers: labels are compared with equals, so case matters
    @Test
    public void testAddLabelsAreCaseSensitive() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("a"));
        assertTrue(graph.add("A"));
        assertEquals(2, graph.vertices().size());
    }

    // ---------------------------------------------------------------- set

    // covers: weight > 0, edge absent, both endpoints not in graph, result 0
    @Test
    public void testSetNewEdgeAddsVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals("expected 0 for a new edge", 0, graph.set("a", "b", 5));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
        assertEquals(Collections.singletonMap("b", 5), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 5), graph.sources("b"));
    }

    // covers: weight > 0, edge absent, both endpoints already in graph
    @Test
    public void testSetNewEdgeBetweenExistingVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        assertEquals(0, graph.set("a", "b", 2));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
        assertEquals(Collections.singletonMap("b", 2), graph.targets("a"));
    }

    // covers: weight > 0, edge absent, one endpoint in graph
    @Test
    public void testSetNewEdgeOneVertexNew() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals(0, graph.set("a", "b", 3));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
    }

    // covers: weight > 0, edge present, result is previous weight
    @Test
    public void testSetUpdatesWeight() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals("expected previous weight", 5, graph.set("a", "b", 8));
        assertEquals(Collections.singletonMap("b", 8), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 8), graph.sources("b"));
        assertEquals(2, graph.vertices().size());
    }

    // covers: weight > 0, edge present, same weight again
    @Test
    public void testSetSameWeightAgain() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals(5, graph.set("a", "b", 5));
        assertEquals(Collections.singletonMap("b", 5), graph.targets("a"));
    }

    // covers: weight = 0, edge present, result previous weight, vertices kept
    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals(5, graph.set("a", "b", 0));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
        assertEquals(Collections.emptyMap(), graph.sources("b"));
        assertEquals("removing an edge must keep its vertices",
                new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
    }

    // covers: weight = 0, edge absent, vertices not in graph: graph not modified
    @Test
    public void testSetZeroNoEdgeDoesNotAddVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "b", 0));
        assertEquals("graph must not be modified", Collections.emptySet(), graph.vertices());
    }

    // covers: weight = 0, edge absent, vertices in graph: other edges kept
    @Test
    public void testSetZeroNoEdgeKeepsOtherEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        assertEquals(0, graph.set("b", "a", 0));
        assertEquals(Collections.singletonMap("b", 1), graph.targets("a"));
        assertEquals(Collections.emptyMap(), graph.targets("b"));
    }

    // covers: direction matters, both directions can have different weights
    @Test
    public void testSetBothDirections() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "b", 1));
        assertEquals(0, graph.set("b", "a", 2));
        assertEquals(Collections.singletonMap("b", 1), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 2), graph.targets("b"));
        assertEquals(Collections.singletonMap("b", 2), graph.sources("a"));
        assertEquals(Collections.singletonMap("a", 1), graph.sources("b"));
    }

    // covers: source = target (self-loop), added then removed
    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "a", 7));
        assertEquals(Collections.singleton("a"), graph.vertices());
        assertEquals(Collections.singletonMap("a", 7), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 7), graph.sources("a"));
        assertEquals(7, graph.set("a", "a", 0));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
        assertEquals(Collections.singleton("a"), graph.vertices());
    }

    // ---------------------------------------------------------------- remove

    // covers: vertex not in graph (empty graph), result false
    @Test
    public void testRemoveFromEmptyGraph() {
        Graph<String> graph = emptyInstance();
        assertFalse(graph.remove("a"));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    // covers: vertex not in graph (non-empty graph), graph unchanged
    @Test
    public void testRemoveMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        assertFalse(graph.remove("c"));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
        assertEquals(Collections.singletonMap("b", 1), graph.targets("a"));
    }

    // covers: vertex in graph with no edges, result true
    @Test
    public void testRemoveIsolatedVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        assertTrue(graph.remove("a"));
        assertEquals(Collections.singleton("b"), graph.vertices());
        assertFalse("second remove must return false", graph.remove("a"));
    }

    // covers: vertex with outgoing and incoming edges, other edges kept
    @Test
    public void testRemoveVertexWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.set("c", "a", 2);
        graph.set("b", "c", 3);
        assertTrue(graph.remove("a"));
        assertEquals(new HashSet<>(Arrays.asList("b", "c")), graph.vertices());
        assertEquals("edge out of removed vertex must go",
                Collections.emptyMap(), graph.sources("b"));
        assertEquals("edge into removed vertex must go",
                Collections.emptyMap(), graph.targets("c"));
        assertEquals("edge not touching the vertex must stay",
                Collections.singletonMap("c", 3), graph.targets("b"));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
        assertEquals(Collections.emptyMap(), graph.sources("a"));
    }

    // covers: vertex with a self-loop
    @Test
    public void testRemoveVertexWithSelfLoop() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "a", 1);
        graph.set("a", "b", 2);
        assertTrue(graph.remove("a"));
        assertEquals(Collections.singleton("b"), graph.vertices());
        assertEquals(Collections.emptyMap(), graph.sources("b"));
    }

    // covers: removed vertex can be added again, without its old edges
    @Test
    public void testRemoveThenAddAgain() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.remove("a");
        assertTrue(graph.add("a"));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
        assertEquals(Collections.emptyMap(), graph.sources("b"));
    }

    // ---------------------------------------------------------------- vertices

    // covers: vertices added by add and by set, and removed by remove
    @Test
    public void testVerticesTracksChanges() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.set("b", "c", 1);
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), graph.vertices());
        graph.remove("b");
        assertEquals(new HashSet<>(Arrays.asList("a", "c")), graph.vertices());
    }

    // covers: changing the returned set does not change the graph
    @Test
    public void testVerticesResultDoesNotExposeGraph() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        Set<String> vertices = graph.vertices();
        try {
            vertices.add("z");
            vertices.remove("a");
        } catch (UnsupportedOperationException e) {
            // an unmodifiable result is also fine
        }
        assertEquals(Collections.singleton("a"), graph.vertices());
    }

    // ---------------------------------------------------------------- sources, targets

    // covers: label not in graph
    @Test
    public void testSourcesTargetsMissingLabel() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        assertEquals(Collections.emptyMap(), graph.sources("z"));
        assertEquals(Collections.emptyMap(), graph.targets("z"));
    }

    // covers: label in graph with no edges
    @Test
    public void testSourcesTargetsIsolatedVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals(Collections.emptyMap(), graph.sources("a"));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
    }

    // covers: many edges into one target, many edges out of one source
    @Test
    public void testSourcesTargetsManyEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "hub", 1);
        graph.set("b", "hub", 2);
        graph.set("c", "hub", 3);
        graph.set("hub", "x", 4);
        graph.set("hub", "y", 5);

        Map<String, Integer> expectedSources = new HashMap<>();
        expectedSources.put("a", 1);
        expectedSources.put("b", 2);
        expectedSources.put("c", 3);
        assertEquals(expectedSources, graph.sources("hub"));

        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("x", 4);
        expectedTargets.put("y", 5);
        assertEquals(expectedTargets, graph.targets("hub"));

        assertEquals("a has one outgoing edge only",
                Collections.singletonMap("hub", 1), graph.targets("a"));
        assertEquals(Collections.emptyMap(), graph.sources("a"));
    }

    // covers: after an edge is removed, its other endpoint's maps change too
    @Test
    public void testSourcesTargetsAfterEdgeRemoved() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.set("c", "b", 2);
        graph.set("a", "b", 0);
        assertEquals(Collections.singletonMap("c", 2), graph.sources("b"));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
    }

    // covers: changing the returned maps does not change the graph
    @Test
    public void testSourcesTargetsResultDoesNotExposeGraph() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        Map<String, Integer> targets = graph.targets("a");
        Map<String, Integer> sources = graph.sources("b");
        try {
            targets.put("z", 9);
            targets.remove("b");
        } catch (UnsupportedOperationException e) {
            // an unmodifiable result is also fine
        }
        try {
            sources.put("z", 9);
            sources.remove("a");
        } catch (UnsupportedOperationException e) {
            // an unmodifiable result is also fine
        }
        assertEquals(Collections.singletonMap("b", 1), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 1), graph.sources("b"));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
    }

}
