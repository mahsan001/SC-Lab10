/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 * * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {
    
    private final List<Vertex> vertices = new ArrayList<>();
    
    // Abstraction function:
    //   AF(vertices) = A directed graph where the set of vertex labels is the
    //                  set of v.getLabel() for all v in the 'vertices' list.
    //                  An edge (source, target, weight) exists if a Vertex v
    //                  with v.getLabel().equals(source) exists, and its internal
    //                  map of outgoing edges contains a mapping from target to weight.
    //
    // Representation invariant:
    //   1. vertices != null
    //   2. No element in 'vertices' list is null.
    //   3. No two Vertex objects in the 'vertices' list have the same label
    //      (i.e., vertex labels are unique).
    //   4. Every Vertex object in 'vertices' must satisfy its own rep invariant.
    //
    // Safety from rep exposure:
    //   - The 'vertices' list is private and final.
    //   - The 'Vertex' class is mutable, which is a risk. We never return
    //     a 'Vertex' object directly to a client.
    //   - 'vertices()' returns a set of (immutable) String labels, not 'Vertex' objects.
    //     The set returned is a defensive copy.
    //   - 'sources()' and 'targets()' return new HashMap objects, not internal
    //     data structures. The 'Vertex' class's 'getOutgoingEdges' method
    //     also returns a defensive copy.
    
    /**
     * Create an empty graph.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }
    
    /**
     * Checks that the representation invariant holds.
     */
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        
        for (Vertex v : vertices) {
            assert v != null : "Vertex list contains a null object";
            v.checkRep(); // Check the invariant of the Vertex object
            
            String label = v.getLabel();
            assert !labels.contains(label) : "Duplicate vertex label found: " + label;
            labels.add(label);
        }
    }

    /**
     * Get the Vertex object corresponding to a label.
     * @param label the vertex label
     * @return the Vertex object, or null if not found
     */
    private Vertex getVertex(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex label cannot be null");
        }
        
        // Check if vertex with this label already exists
        if (getVertex(vertex) != null) {
            return false;
        }
        
        // Add a new Vertex object
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source or target vertex cannot be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Weight cannot be negative");
        }
        
        // Get or create the source vertex
        Vertex sourceVertex = getVertex(source);
        if (sourceVertex == null) {
            sourceVertex = new Vertex(source);
            vertices.add(sourceVertex);
        }
        
        // Get or create the target vertex (per spec)
        // Even if an edge is added, the target vertex must exist.
        if (getVertex(target) == null) {
            vertices.add(new Vertex(target));
        }
        
        // Let the Vertex object handle its own edge management
        int prevWeight = sourceVertex.setOrRemoveOutgoingEdge(target, weight);
        
        checkRep();
        return prevWeight;
    }
    
    @Override public boolean remove(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex label cannot be null");
        }
        
        // Find the vertex to remove
        Vertex vertexToRemove = getVertex(vertex);
        if (vertexToRemove == null) {
            return false; // Vertex not in graph
        }
        
        // Remove it from the list
        vertices.remove(vertexToRemove);
        
        // Now, we must remove all INCOMING edges to this vertex
        // To do this, we iterate through all remaining vertices
        // and remove any outgoing edges they had to the removed vertex.
        for (Vertex v : vertices) {
            // setOrRemoveEdge with weight 0 acts as a remover
            v.setOrRemoveOutgoingEdge(vertex, 0);
        }
        
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        // Return an unmodifiable view for safety
        return Collections.unmodifiableSet(labels);
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> sourceMap = new HashMap<>();
        
        // This is the slow operation for this rep.
        // We must check every vertex to see if it targets 'target'.
        for (Vertex v : vertices) {
            // Get a copy of the vertex's outgoing edges
            Map<String, Integer> vTargets = v.getOutgoingEdges();
            
            if (vTargets.containsKey(target)) {
                sourceMap.put(v.getLabel(), vTargets.get(target));
            }
        }
        
        return sourceMap;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        // This is the fast operation for this rep.
        Vertex sourceVertex = getVertex(source);
        
        if (sourceVertex == null) {
            return Collections.emptyMap(); // No such source vertex
        }
        
        // getOutgoingEdges() returns a defensive copy
        return sourceVertex.getOutgoingEdges();
    }
    
    /**
     * Get a string representation of the graph.
     * @return a human-readable string representation of the graph,
     * listing vertices and their outgoing edges.
     */
    @Override public String toString() {
        if (vertices.isEmpty()) {
            return "Empty graph";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Graph:\n");
        for (Vertex v : vertices) {
            sb.append("  ").append(v.toString()).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Represents a vertex in the graph.
 * This class is mutable.
 * This class is internal to the rep of ConcreteVerticesGraph.
 */
class Vertex {
    
    private final String label;
    private final Map<String, Integer> outgoingEdges;
    
    // Abstraction function:
    //   AF(label, outgoingEdges) = A vertex with the name 'label'. It has
    //                              directed, weighted edges to all vertex labels
    //                              in outgoingEdges.keySet(), with their
    //                              corresponding weights in outgoingEdges.values().
    //
    // Representation invariant:
    //   1. label != null
    //   2. outgoingEdges != null
    //   3. No key in outgoingEdges is null.
    //   4. No value in outgoingEdges is null.
    //   5. All values (weights) in outgoingEdges are > 0.
    //
    // Safety from rep exposure:
    //   - 'label' is private, final, and immutable (String).
    //   - 'outgoingEdges' map is private and final.
    //   - The 'getLabel()' method returns the immutable label.
    //   - The 'getOutgoingEdges()' method returns an unmodifiable defensive copy
    //     of the map, preventing clients from modifying the internal state.
    //   - Other methods ('setOrRemoveOutgoingEdge') are package-private
    //     or private, intended for use only by ConcreteVerticesGraph.
    
    /**
     * Create a new vertex with a given label.
     * @param label the label for this vertex, non-null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("Vertex label cannot be null");
        }
        this.label = label;
        this.outgoingEdges = new HashMap<>();
        checkRep();
    }
    
    /**
     * Check the representation invariant.
     */
    void checkRep() {
        assert label != null;
        assert outgoingEdges != null;
        for (Map.Entry<String, Integer> entry : outgoingEdges.entrySet()) {
            assert entry.getKey() != null : "Edge target label is null";
            assert entry.getValue() != null : "Edge weight is null";
            assert entry.getValue() > 0 : "Edge weight is not positive";
        }
    }
    
    /**
     * @return the label of this vertex
     */
    public String getLabel() {
        return label;
    }

    /**
     * Get an unmodifiable copy of the outgoing edges from this vertex.
     * @return a map where keys are target vertex labels and values are
     * positive edge weights.
     */
    public Map<String, Integer> getOutgoingEdges() {
        // Return a defensive copy to prevent rep exposure
        return Collections.unmodifiableMap(new HashMap<>(outgoingEdges));
    }
    
    /**
     * Add, update, or remove an outgoing edge from this vertex.
     * @param target the label of the target vertex
     * @param weight the weight of the edge. If weight is 0, the edge is
     * removed. If weight > 0, the edge is added or updated.
     * @return the previous weight of the edge, or 0 if no edge existed.
     */
    public int setOrRemoveOutgoingEdge(String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight cannot be negative");
        }
        
        int prevWeight = outgoingEdges.getOrDefault(target, 0);
        
        if (weight > 0) {
            // Add or update the edge
            outgoingEdges.put(target, weight);
        } else {
            // Remove the edge if weight is 0
            outgoingEdges.remove(target);
        }
        
        checkRep();
        return prevWeight;
    }
    
    /**
     * Get a string representation of the vertex and its outgoing edges.
     * @return a string in the format "label -> {target1=weight1, target2=weight2}"
     */
    @Override public String toString() {
        return label + " -> " + outgoingEdges.toString();
    }
    
    // Optional: Implement equals() and hashCode() based on the label
    // for robust use in collections, although not strictly needed here
    // as the graph class manages uniqueness.
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Vertex that = (Vertex) obj;
        
        // Vertices are unique by their label
        return label.equals(that.label);
    }
    
    @Override
    public int hashCode() {
        return label.hashCode();
    }
}