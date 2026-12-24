package id.belajar.strukturdata;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

/** Graph tak berarah berbobot. Tetangga ditelusuri sesuai urutan edge ditambahkan. */
public final class Graph<T> {
    private static final class Vertex<T> {
        final T value;
        final int index;
        final DynamicArray<Vertex<T>> neighbors = new DynamicArray<>();
        Vertex(T value, int index) {
            this.value = value;
            this.index = index;
        }
        @Override public String toString() { return value.toString(); }
    }

    private final SimpleHashMap<T, Vertex<T>> vertices = new SimpleHashMap<>();
    private final DynamicArray<Vertex<T>> orderedVertices = new DynamicArray<>();
    private final DynamicArray<Edge<T>> edges = new DynamicArray<>();

    public record Edge<T>(T from, T to, int weight) {}

    /** Forest baru dengan semua vertex, termasuk vertex terisolasi. */
    public record SpanningForest<T>(Graph<T> graph, long totalWeight, int componentCount) {}

    public int size() { return orderedVertices.size(); }

    public boolean addVertex(T value) {
        Objects.requireNonNull(value);
        if (vertices.containsKey(value)) return false;
        Vertex<T> vertex = new Vertex<>(value, size());
        vertices.put(value, vertex);
        orderedVertices.add(vertex);
        return true;
    }

    public boolean addEdge(T from, T to) {
        return addEdge(from, to, 1);
    }

    public boolean addEdge(T from, T to, int weight) {
        Vertex<T> a = requireVertex(from);
        Vertex<T> b = requireVertex(to);
        if (a == b || a.neighbors.indexOf(b) >= 0) return false;
        appendEdge(a, b, weight);
        return true;
    }

    private void appendEdge(Vertex<T> a, Vertex<T> b, int weight) {
        a.neighbors.add(b);
        b.neighbors.add(a);
        edges.add(new Edge<>(a.value, b.value, weight));
    }

    public boolean removeEdge(T from, T to) {
        Vertex<T> a = requireVertex(from);
        Vertex<T> b = requireVertex(to);
        int index = a.neighbors.indexOf(b);
        if (index < 0) return false;
        a.neighbors.remove(index);
        b.neighbors.remove(b.neighbors.indexOf(a));
        for (int i = 0; i < edges.size(); i++) {
            Edge<T> edge = edges.get(i);
            if ((edge.from().equals(from) && edge.to().equals(to))
                    || (edge.from().equals(to) && edge.to().equals(from))) {
                edges.remove(i);
                break;
            }
        }
        return true;
    }

    /** Salinan daftar edge, satu entri per pasangan vertex tak berarah. */
    public DynamicArray<Edge<T>> edges() {
        DynamicArray<Edge<T>> copy = new DynamicArray<>();
        for (int i = 0; i < edges.size(); i++) copy.add(edges.get(i));
        return copy;
    }

    public SpanningForest<T> kruskal() { return kruskal(false); }

    public SpanningForest<T> kruskal(boolean trace) {
        Graph<T> forest = new Graph<>();
        for (int i = 0; i < size(); i++) forest.addVertex(orderedVertices.get(i).value);

        @SuppressWarnings("unchecked")
        Edge<T>[] sorted = (Edge<T>[]) new Edge<?>[edges.size()];
        for (int i = 0; i < edges.size(); i++) sorted[i] = edges.get(i);
        // Sort stabil mempertahankan urutan penyisipan untuk bobot yang sama.
        Arrays.sort(sorted, Comparator.comparingInt(Edge::weight));

        DisjointSet components = new DisjointSet(size());
        long total = 0;
        int componentCount = size();
        for (Edge<T> edge : sorted) {
            boolean accepted = components.union(
                    requireVertex(edge.from()).index, requireVertex(edge.to()).index);
            if (accepted) {
                forest.appendEdge(forest.requireVertex(edge.from()),
                        forest.requireVertex(edge.to()), edge.weight());
                total += edge.weight();
                componentCount--;
            }
            if (trace) {
                System.out.printf("%s -- %s | bobot %d | %s%n", edge.from(), edge.to(),
                        edge.weight(), accepted ? "diterima" : "ditolak (membentuk siklus)");
            }
        }
        return new SpanningForest<>(forest, total, componentCount);
    }

    /** Union-find dengan path compression dan union by size. */
    private static final class DisjointSet {
        private final int[] parent;
        private final int[] size;

        DisjointSet(int count) {
            parent = new int[count];
            size = new int[count];
            for (int i = 0; i < count; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        private int find(int index) {
            if (parent[index] != index) parent[index] = find(parent[index]);
            return parent[index];
        }

        boolean union(int first, int second) {
            int a = find(first);
            int b = find(second);
            if (a == b) return false;
            if (size[a] < size[b]) {
                int swap = a;
                a = b;
                b = swap;
            }
            parent[b] = a;
            size[a] += size[b];
            return true;
        }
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
        long adjacencyCount = 0;
        for (int i = 0; i < size(); i++) {
            Vertex<T> vertex = orderedVertices.get(i);
            adjacencyCount += vertex.neighbors.size();
            for (int j = 0; j < vertex.neighbors.size(); j++) {
                Vertex<T> neighbor = vertex.neighbors.get(j);
                if (neighbor == vertex || neighbor.neighbors.indexOf(vertex) < 0) return false;
            }
        }
        if (adjacencyCount != 2L * edges.size()) return false;
        for (int i = 0; i < edges.size(); i++) {
            Edge<T> edge = edges.get(i);
            if (requireVertex(edge.from()).neighbors.indexOf(requireVertex(edge.to())) < 0) return false;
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
