package id.belajar.strukturdata;

import java.util.Objects;

/** Graph tak berarah dengan adjacency list. Tetangga ditelusuri sesuai urutan edge ditambahkan. */
public final class Graph<T> {
    private static final class Vertex<T> {
        final T value;
        final DynamicArray<Vertex<T>> neighbors = new DynamicArray<>();
        Vertex(T value) { this.value = value; }
        @Override public String toString() { return value.toString(); }
    }

    private final SimpleHashMap<T, Vertex<T>> vertices = new SimpleHashMap<>();
    private final DynamicArray<Vertex<T>> orderedVertices = new DynamicArray<>();

    public int size() { return orderedVertices.size(); }

    public boolean addVertex(T value) {
        Objects.requireNonNull(value);
        if (vertices.containsKey(value)) return false;
        Vertex<T> vertex = new Vertex<>(value);
        vertices.put(value, vertex);
        orderedVertices.add(vertex);
        return true;
    }

    public boolean addEdge(T from, T to) {
        Vertex<T> a = requireVertex(from);
        Vertex<T> b = requireVertex(to);
        if (a == b || a.neighbors.indexOf(b) >= 0) return false;
        a.neighbors.add(b);
        b.neighbors.add(a);
        return true;
    }

    public boolean removeEdge(T from, T to) {
        Vertex<T> a = requireVertex(from);
        Vertex<T> b = requireVertex(to);
        int index = a.neighbors.indexOf(b);
        if (index < 0) return false;
        a.neighbors.remove(index);
        b.neighbors.remove(b.neighbors.indexOf(a));
        return true;
    }

    private Vertex<T> requireVertex(T value) {
        Vertex<T> vertex = vertices.get(value);
        if (vertex == null) throw new IllegalArgumentException("Vertex tidak ditemukan: " + value);
        return vertex;
    }

    public DynamicArray<T> bfs(T start) { return bfs(start, false); }

    public DynamicArray<T> bfs(T start, boolean trace) {
        DynamicArray<T> order = new DynamicArray<>();
        SimpleHashMap<T, Boolean> visited = new SimpleHashMap<>();
        LinkedQueue<Vertex<T>> queue = new LinkedQueue<>();
        Vertex<T> first = requireVertex(start);
        queue.enqueue(first);
        visited.put(first.value, true);
        while (!queue.isEmpty()) {
            Vertex<T> vertex = queue.dequeue();
            order.add(vertex.value);
            for (int i = 0; i < vertex.neighbors.size(); i++) {
                Vertex<T> next = vertex.neighbors.get(i);
                if (!visited.containsKey(next.value)) {
                    visited.put(next.value, true); // Tandai ketika enqueue, agar tidak masuk dua kali.
                    queue.enqueue(next);
                }
            }
            if (trace) System.out.println("BFS kunjungi " + vertex + " | queue " + queue);
        }
        return order;
    }

    public DynamicArray<T> dfs(T start) { return dfs(start, false); }

    /** DFS iteratif memakai stack sendiri. Push tetangga dari kanan ke kiri. */
    public DynamicArray<T> dfs(T start, boolean trace) {
        DynamicArray<T> order = new DynamicArray<>();
        SimpleHashMap<T, Boolean> visited = new SimpleHashMap<>();
        ArrayStack<Vertex<T>> stack = new ArrayStack<>();
        stack.push(requireVertex(start));
        while (!stack.isEmpty()) {
            Vertex<T> vertex = stack.pop();
            if (visited.containsKey(vertex.value)) continue;
            visited.put(vertex.value, true);
            order.add(vertex.value);
            for (int i = vertex.neighbors.size() - 1; i >= 0; i--) {
                Vertex<T> next = vertex.neighbors.get(i);
                if (!visited.containsKey(next.value)) stack.push(next);
            }
            if (trace) System.out.println("DFS kunjungi " + vertex + " | stack " + stack);
        }
        return order;
    }

    public boolean validateInvariant() {
        if (vertices.size() != size() || !vertices.validateInvariant()) return false;
        for (int i = 0; i < size(); i++) {
            Vertex<T> vertex = orderedVertices.get(i);
            for (int j = 0; j < vertex.neighbors.size(); j++) {
                Vertex<T> neighbor = vertex.neighbors.get(j);
                if (neighbor == vertex || neighbor.neighbors.indexOf(vertex) < 0) return false;
            }
        }
        return true;
    }

    @Override public String toString() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < size(); i++) {
            Vertex<T> vertex = orderedVertices.get(i);
            result.append(vertex).append(" -> ").append(vertex.neighbors).append('\n');
        }
        return result.toString();
    }
}
