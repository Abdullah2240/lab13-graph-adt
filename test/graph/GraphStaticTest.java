/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import org.junit.Test;

/**
 * Tests for static methods of Graph.
 * 
 * To facilitate testing multiple implementations of Graph, instance methods are
 * tested in GraphInstanceTest.
 */
public class GraphStaticTest {
    
    // Testing strategy
    //   empty()
    //     no inputs, only output is empty graph
    //     observe with vertices()
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testEmptyVerticesEmpty() {
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), Graph.empty().vertices());
    }
    
    //   other vertex label types
    //     Integer labels: add, set, sources, targets work with non-String labels

    @Test
    public void testEmptyWithIntegerLabels() {
        Graph<Integer> graph = Graph.empty();
        assertTrue(graph.add(1));
        assertEquals(0, graph.set(1, 2, 5));
        assertEquals(new HashSet<>(Arrays.asList(1, 2)), graph.vertices());
        assertEquals(Collections.singletonMap(2, 5), graph.targets(1));
        assertEquals(Collections.singletonMap(1, 5), graph.sources(2));
    }

}
