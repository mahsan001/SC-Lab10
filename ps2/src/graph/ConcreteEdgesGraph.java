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
public class ConcreteEdgesGraph implements Graph<String> {
    
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();
    
    // Abstraction function:
    //   AF(vertices, edges) = A directed graph where the set of vertices is
    //                         'vertices' and the set of edges is 'edges'.
    //
    // Representation invariant:
    //   1. vertices != null
    //   2. edges != null
    //   3. No edge in 'edges' can be null.
    //   4. For every edge (e) in 'edges', e.getSource() and e.getTarget() must
    //      both be contained in the 'vertices' set.
    //   5. There are no duplicate edges: for any two distinct edges e1, e2 in 'edges',
    //      it is not the case that e1.getSource().equals(e2.getSource()) and
    //      e1.getTarget().equals(e2.getTarget()).
    //
    // Safety from rep exposure:
    //   - All fields ('vertices' and 'edges') are private and final.
    //   - The 'vertices' set and 'edges' list store immutable types 
    //     (String and the immutable Edge).
    //   - The 'vertices()' method returns an unmodifiable copy of the vertices set,
    //     preventing client code from modifying the internal set.
    //   - The 'sources()' and 'targets()' methods return new HashMap objects, 
    //     so modifications to them do not affect the graph's internal state.
    //   - The internal Edge class is immutable, so returning Edge objects 
    //     (if we did) would be safe (though we don't).
    
    /**
     * Create an empty graph.
     */
    public ConcreteEdgesGraph() {
        checkRep();
    }
    
    /**
     * Checks that the representation invariant holds.
     */
    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        
        // Check RI part 3 & 4
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource()) : "Edge source not in vertices set";
            assert vertices.contains(e.getTarget()) : "Edge target not in vertices set";
        }
        
        // Check RI part 5 (no duplicate source-target pairs)
        // This is a bit slow (O(N^2)), but checkRep is for debugging.
        // A faster way uses a temporary HashSet.
        Set<String> edgePairs = new HashSet<>();
        for (Edge e : edges) {
            String pair = e.getSource() + "->" + e.getTarget();
            assert !edgePairs.contains(pair) : "Duplicate edge found: " + pair;
            edgePairs.add(pair);
        }
    }
    
    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }
        boolean added = vertices.add(vertex);
        checkRep(); // Check RI after mutation
        return added;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source or target vertex cannot be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Weight cannot be negative");
        }
        
        // Add vertices to the graph if they don't already exist
        // This is per the spec: "vertices... are added to the graph if they do not already exist."
        this.add(source);
        this.add(target);
        
        int previousWeight = 0;
        
        // Find and remove the existing edge, if any
        for (Iterator<Edge> iterator = edges.iterator(); iterator.hasNext(); ) {
            Edge edge = iterator.next();
            if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
                previousWeight = edge.getWeight();
                iterator.remove(); // Remove the old edge
                break; // An edge is unique (source, target), so we can stop
            }
        }
        
        // If weight > 0, add the new or updated edge
        // If weight == 0, we've already removed the edge (if it existed)
        // and we just return the previousWeight.
        if (weight > 0) {
            edges.add(new Edge(source, target, weight));
        }
        
        checkRep(); // Check RI after mutation
        return previousWeight;
    }
    
    @Override public boolean remove(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }
        
        // Check if vertex exists. If not, return false.
        if (!vertices.contains(vertex)) {
            return false;
        }
        
        // Remove the vertex from the set
        vertices.remove(vertex);
        
        // Remove all edges connected to this vertex (incoming or outgoing)
        // We use an iterator to safely remove items while iterating.
        for (Iterator<Edge> iterator = edges.iterator(); iterator.hasNext(); ) {
            Edge edge = iterator.next();
            if (edge.getSource().equals(vertex) || edge.getTarget().equals(vertex)) {
                iterator.remove();
            }
        }
        
        checkRep(); // Check RI after mutation
        return true;
    }
    
    @Override public Set<String> vertices() {
        // Return a defensive copy to prevent rep exposure
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> sourceMap = new HashMap<>();
        
        // Iterate over all edges
        for (Edge edge : edges) {
            // If this edge points to our target, add its source to the map
            if (edge.getTarget().equals(target)) {
                sourceMap.put(edge.getSource(), edge.getWeight());
            }
        }
        
        // The new map is safe to return; it's not part of the rep.
        return sourceMap;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> targetMap = new HashMap<>();
        
        // Iterate over all edges
        for (Edge edge : edges) {
            // If this edge starts from our source, add its target to the map
            if (edge.getSource().equals(source)) {
                targetMap.put(edge.getTarget(), edge.getWeight());
            }
        }
        
        // The new map is safe to return; it's not part of the rep.
        return targetMap;
    }
    
    /**
     * Get a string representation of the graph.
     * @return a human-readable string representation of the graph,
     * listing vertices and edges.
     */
    @Override public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Graph vertices: ").append(vertices.toString()).append("\n");
        sb.append("Graph edges: [\n");
        for (Edge edge : edges) {
            sb.append("  ").append(edge.toString()).append("\n");
        }
        sb.append("]");
        return sb.toString();
    }
}

/**
 * Represents a directed, weighted edge in the graph.
 * This class is immutable.
 * This class is internal to the rep of ConcreteEdgesGraph.
 */
class Edge {
    
    private final String source;
    private final String target;
    private final int weight;
    
    // Abstraction function:
    //   AF(source, target, weight) = A directed edge from the vertex 'source'
    //                                to the vertex 'target' with a 'weight'.
    //
    // Representation invariant:
    //   1. source != null
    //   2. target != null
    //   3. weight > 0 (as per Graph spec, edges in the graph have positive weight;
    //      a weight of 0 in set() means "no edge").
    //
    // Safety from rep exposure:
    //   - All fields (source, target, weight) are private and final.
    //   - The fields are of immutable types (String and int).
    //   - No methods mutate the state. Getters return the immutable fields directly.
    
    /**
     * Create a new edge.
     * @param source source vertex label
     * @param target target vertex label
     * @param weight positive weight of the edge
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source or target cannot be null");
        }
        // Per Graph spec, edges in the graph must have a *positive* weight.
        if (weight <= 0) {
            throw new IllegalArgumentException("Edge weight must be positive");
        }
        
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }
    
    /**
     * Check the representation invariant.
     */
    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight > 0;
    }
    
    /**
     * @return the source vertex of this edge
     */
    public String getSource() {
        return source;
    }
    
    /**
     * @return the target vertex of this edge
     */
    public String getTarget() {
        return target;
    }
    
    /**
     * @return the weight of this edge
     */
    public int getWeight() {
        return weight;
    }
    
    /**
     * Get a string representation of the edge.
     * @return a human-readable string in the format "source -> target (weight)"
     */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
    
    // Optional: Implement equals() and hashCode() for robustness,
    // although they are not strictly required by the rep invariant logic.
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Edge that = (Edge) obj;
        
        return weight == that.weight &&
               source.equals(that.source) &&
               target.equals(that.target);
    }
    
    @Override
    public int hashCode() {
        int result = source.hashCode();
        result = 31 * result + target.hashCode();
        result = 31 * result + weight;
        return result;
    }
}