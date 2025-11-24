package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Concrete test class for ConcreteEdgesGraph.
 * 
 * Runs all tests from GraphInstanceTest and adds implementation-specific tests.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph(); // match your non-generic class
    }

    // -------------------------
    // ConcreteEdgesGraph.toString() tests
    // -------------------------

    
    @Test
    public void testToStringWithEdges() {
        ConcreteEdgesGraph graph = new ConcreteEdgesGraph();
        graph.set("x", "y", 5);
        String result = graph.toString();
        assertTrue(result.contains("x"));
        assertTrue(result.contains("y"));
        assertTrue(result.contains("5"));
    }

    @Test
    public void testToStringMultipleEdges() {
        ConcreteEdgesGraph graph = new ConcreteEdgesGraph();
        graph.set("a", "b", 1);
        graph.set("b", "c", 2);
        graph.set("c", "a", 3);
        String result = graph.toString();
        assertTrue(result.contains("a"));
        assertTrue(result.contains("b"));
        assertTrue(result.contains("c"));
        assertTrue(result.contains("1"));
        assertTrue(result.contains("2"));
        assertTrue(result.contains("3"));
    }
}
