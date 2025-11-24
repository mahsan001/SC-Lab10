package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Concrete test class for ConcreteVerticesGraph.
 * 
 * Runs all tests from GraphInstanceTest and adds implementation-specific tests.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph(); // match your non-generic class
    }

    // -------------------------
    // ConcreteVerticesGraph.toString() tests
    // -------------------------

    

    @Test
    public void testToStringWithEdges() {
        ConcreteVerticesGraph graph = new ConcreteVerticesGraph();
        graph.set("a", "b", 3);
        String result = graph.toString();
        assertTrue(result.contains("a"));
        assertTrue(result.contains("b"));
        assertTrue(result.contains("3"));
    }

    @Test
    public void testToStringMultipleEdges() {
        ConcreteVerticesGraph graph = new ConcreteVerticesGraph();
        graph.set("a", "b", 2);
        graph.set("b", "c", 5);
        graph.set("c", "a", 1);
        String result = graph.toString();
        assertTrue(result.contains("a"));
        assertTrue(result.contains("b"));
        assertTrue(result.contains("c"));
        assertTrue(result.contains("2"));
        assertTrue(result.contains("5"));
        assertTrue(result.contains("1"));
    }
}
