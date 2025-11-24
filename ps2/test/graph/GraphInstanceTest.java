/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInsta`nce().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {
    
   
    
    /**
     * Overridden by implementation-specific test classes.
     * * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testInitialVerticesEmpty() {
        // test creating new graph
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    // --- Tests for add() ---
    
    @Test
    public void testAddVertexNew() {
        Graph<String> graph = emptyInstance();
        // test adding vertex
        assertTrue("expected add() to return true for new vertex", graph.add("a"));
        // test checking vertices list
        assertEquals("expected graph to contain one vertex",
                new HashSet<>(Arrays.asList("a")), graph.vertices());
    }
    
    @Test
    public void testAddVertexDuplicate() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        // test preventing duplicates
        assertFalse("expected add() to return false for duplicate vertex", graph.add("a"));
        assertEquals("expected graph to still contain only one vertex",
                1, graph.vertices().size());
    }
    
    // --- Tests for set() ---
    
    @Test
    public void testSetAddEdgeNewVertices() {
        Graph<String> graph = emptyInstance();
        // test adding edge (which adds vertices)
        int prevWeight = graph.set("a", "b", 5);
        
        assertEquals("expected 0 previous weight", 0, prevWeight);
        // test checking vertices list
        assertEquals("expected vertices to be added",
                new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
        
        // test checking edge sources and targets
        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("b", 5);
        assertEquals("expected 'a' to target 'b'", expectedTargets, graph.targets("a"));
        
        Map<String, Integer> expectedSources = new HashMap<>();
        expectedSources.put("a", 5);
        assertEquals("expected 'b' to have source 'a'", expectedSources, graph.sources("b"));
    }
    
    @Test
    public void testSetUpdateEdgeWeight() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        // test updating edge
        int prevWeight = graph.set("a", "b", 10);
        
        assertEquals("expected 5 previous weight", 5, prevWeight);
        
        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("b", 10);
        assertEquals("expected 'a' to target 'b' with new weight", expectedTargets, graph.targets("a"));
    }
    
    @Test
    public void testSetRemoveEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        // test deleting edge
        int prevWeight = graph.set("a", "b", 0);
        
        assertEquals("expected 5 previous weight", 5, prevWeight);
        assertEquals("expected 'a' to have no targets",
                Collections.emptyMap(), graph.targets("a"));
        assertEquals("expected 'b' to have no sources",
                Collections.emptyMap(), graph.sources("b"));
    }
    
    @Test
    public void testSetRemoveNonExistentEdge() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        int prevWeight = graph.set("a", "b", 0);
        
        assertEquals("expected 0 previous weight", 0, prevWeight);
        assertEquals("expected 'a' to have no targets",
                Collections.emptyMap(), graph.targets("a"));
    }

    @Test
    public void testSetAddSelfLoop() {
        Graph<String> graph = emptyInstance();
        int prevWeight = graph.set("a", "a", 7);
        
        assertEquals("expected 0 previous weight", 0, prevWeight);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("a", 7);
        
        assertEquals("expected 'a' to target itself", expected, graph.targets("a"));
        assertEquals("expected 'a' to be its own source", expected, graph.sources("a"));
    }

    // --- Tests for remove() ---
    
    @Test
    public void testRemoveExistingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        // test removing vertex
        assertTrue("expected remove() to return true", graph.remove("a"));
        assertFalse("expected vertex 'a' to be gone", graph.vertices().contains("a"));
        assertEquals("expected graph to be empty", 0, graph.vertices().size());
    }
    
    @Test
    public void testRemoveNonExistentVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertFalse("expected remove() to return false", graph.remove("b"));
        assertEquals("expected graph to be unchanged",
                new HashSet<>(Arrays.asList("a")), graph.vertices());
    }
    
    @Test
    public void testRemoveVertexWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.set("b", "c", 2);
        graph.set("d", "b", 3);
        
        // test removing vertex
        assertTrue("expected remove() to return true for 'b'", graph.remove("b"));
        
        // test checking vertices list
        Set<String> expectedVertices = new HashSet<>(Arrays.asList("a", "c", "d"));
        assertEquals("expected 'b' to be removed", expectedVertices, graph.vertices());
        
        // test checking edge sources and targets
        assertEquals("expected 'a' to have no targets",
                Collections.emptyMap(), graph.targets("a"));
        assertEquals("expected 'd' to have no targets",
                Collections.emptyMap(), graph.targets("d"));
        assertEquals("expected 'c' to have no sources",
                Collections.emptyMap(), graph.sources("c"));
    }
    
    // --- Tests for vertices() ---
    
    @Test
    public void testVerticesMultiple() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        graph.add("c");
        
        Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c"));
        assertEquals("expected all vertices", expected, graph.vertices());
    }
    
    @Test
    public void testVerticesDefensiveCopy() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        Set<String> vertices = graph.vertices();
        
        try {
            vertices.add("b");
        } catch (UnsupportedOperationException e) {
            // This is okay, if the implementation returned an unmodifiable view
            return;
        }
        
        // If adding to the returned set succeeded, test that the original graph is unchanged
        assertEquals("graph should not be modified by changing returned set",
                new HashSet<>(Arrays.asList("a")), graph.vertices());
    }
    
    // --- Tests for sources() ---
    
    @Test
    public void testSourcesEmpty() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals("expected no sources",
                Collections.emptyMap(), graph.sources("a"));
    }
    
    @Test
    public void testSourcesNonExistentTarget() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals("expected no sources for non-existent vertex",
                Collections.emptyMap(), graph.sources("b"));
    }
    
    @Test
    public void testSourcesMultiple() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "c", 1);
        graph.set("b", "c", 2);
        
        Map<String, Integer> expected = new HashMap<>();
        expected.put("a", 1);
        expected.put("b", 2);
        
        assertEquals("expected multiple sources", expected, graph.sources("c"));
    }
    
    @Test
    public void testSourcesDefensiveCopy() {	
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        Map<String, Integer> sources = graph.sources("b");
        
        try {
            sources.put("c", 3);
        } catch (UnsupportedOperationException e) {
            // This is okay, if the implementation returned an unmodifiable view
            return;
        }
        
        // If putting into the returned map succeeded, test that the original graph is unchanged
        Map<String, Integer> expected = new HashMap<>();
        expected.put("a", 1);
        assertEquals("graph should not be modified by changing returned map",
                expected, graph.sources("b"));
    }

    // --- Tests for targets() ---
    
    @Test
    public void testTargetsEmpty() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals("expected no targets",
                Collections.emptyMap(), graph.targets("a"));
    }
    
    @Test
    public void testTargetsNonExistentSource() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals("expected no targets for non-existent vertex",
                Collections.emptyMap(), graph.targets("b"));
    }
    
    @Test
    public void testTargetsMultiple() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.set("a", "c", 2);
        
        Map<String, Integer> expected = new HashMap<>();
        expected.put("b", 1);
        expected.put("c", 2);
        
        assertEquals("expected multiple targets", expected, graph.targets("a"));
    }
    
    @Test
    public void testTargetsDefensiveCopy() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        Map<String, Integer> targets = graph.targets("a");
        
        try {
            targets.put("c", 3);
        } catch (UnsupportedOperationException e) {
            // This is okay, if the implementation returned an unmodifiable view
            return;
        }
        
        // If putting into the returned map succeeded, test that the original graph is unchanged
        Map<String, Integer> expected = new HashMap<>();
        expected.put("b", 1);
        assertEquals("graph should not be modified by changing returned map",
                expected, graph.targets("a"));
    }
}
