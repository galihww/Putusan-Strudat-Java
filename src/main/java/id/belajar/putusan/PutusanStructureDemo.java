package id.belajar.putusan;

import id.belajar.strukturdata.AVLTree;
import id.belajar.strukturdata.BinarySearchTree;
import id.belajar.strukturdata.BinaryTree;
import id.belajar.strukturdata.DynamicArray;
import id.belajar.strukturdata.Graph;
import id.belajar.strukturdata.LinkedQueue;
import id.belajar.strukturdata.SimpleHashMap;
import id.belajar.strukturdata.SimpleHashMap;

import java.util.Comparator;

/** Studi kasus bagi struktur data tambahan dengan kumpulan objek putusan yang sama. */
public final class PutusanStructureDemo {
    private PutusanStructureDemo() {}

    // Nomor perkara berbeda dapat memiliki vonis sama. Case ID menjadi pembeda.
    public static final Comparator<PutusanNarkotika> BY_VONIS = Comparator
            .comparingInt(PutusanNarkotika::getVonisBulan)
            .thenComparing(PutusanNarkotika::getCaseId);

    public static void run(DynamicArray<PutusanNarkotika> records) {
        demoQueue(records);
        demoHashMap(records);
        demoTrees(records);
        demoGraph(records);
    }

    private static void demoQueue(DynamicArray<PutusanNarkotika> records) {
        System.out.println("\n=== QUEUE: antrean verifikasi (FIFO) ===");
        LinkedQueue<PutusanNarkotika> queue = new LinkedQueue<>();
        for (int i = 0; i < records.size(); i++) {
            PutusanNarkotika record = records.get(i);
            queue.enqueue(record);
            System.out.println("enqueue " + record.getCaseId());
        }
        System.out.println("Front (peek): " + queue.peek().ringkasan());
        System.out.println("Diproses (dequeue): " + queue.dequeue().ringkasan());
        System.out.println("Sisa antrean: " + queue);
        System.out.println("Invariant: " + queue.validateInvariant());
    }

    private static void demoHashMap(DynamicArray<PutusanNarkotika> records) {
        System.out.println("\n=== HASHMAP: indeks nomor perkara ===");
        SimpleHashMap<String, PutusanNarkotika> index = new SimpleHashMap<>();
        for (int i = 0; i < records.size(); i++) {
            PutusanNarkotika record = records.get(i);
            index.put(record.getNomorPerkara(), record);
        }
        String key = records.get(0).getNomorPerkara();
        System.out.println("Bucket setelah seluruh penyisipan:\n" + index.bucketView());
        System.out.println("get(" + key + "): " + index.get(key));
        System.out.println("containsKey(tidak-ada): " + index.containsKey("tidak-ada"));
        System.out.println("remove: " + index.remove(key));
        index.put(key, records.get(0));
        System.out.println("Restore & invariant: " + index.validateInvariant());
    }

    private static void demoTrees(DynamicArray<PutusanNarkotika> records) {
        BinaryTree<PutusanNarkotika> binary = new BinaryTree<>();
        BinarySearchTree<PutusanNarkotika> bst = new BinarySearchTree<>(BY_VONIS);
        AVLTree<PutusanNarkotika> avl = new AVLTree<>(BY_VONIS);
        for (int i = 0; i < records.size(); i++) {
            PutusanNarkotika record = records.get(i);
            binary.add(record);
            bst.add(record);
            int previous = avl.rotationCount();
            avl.add(record);
            System.out.println("AVL insert " + record.getCaseId() + " | rotasi: "
                    + (avl.rotationCount() - previous));
        }
        System.out.println("\n=== BINARY TREE: pengisian per level ===");
        System.out.print(binary.treeView());
        System.out.println("Preorder: " + ids(binary.preOrder()));
        System.out.println("Inorder: " + ids(binary.inOrder()));
        System.out.println("Postorder: " + ids(binary.postOrder()));
        System.out.println("Level order (BFS): " + ids(binary.levelOrder()));
        System.out.println("Invariant: " + binary.validateInvariant());

        System.out.println("\n=== BST: terurut berdasarkan vonis, lalu caseId ===");
        System.out.print(bst.treeView());
        System.out.println("Inorder: " + ids(bst.inOrder()));
        System.out.println("Cari: " + bst.find(records.get(0)));
        System.out.println("\n=== AVL: BST dengan rotasi penyeimbang ===");
        System.out.print(avl.treeView());
        System.out.println("Inorder: " + ids(avl.inOrder()));
        System.out.println("Tinggi BST=" + bst.height() + ", tinggi AVL=" + avl.height()
                + ", jumlah rotasi AVL=" + avl.rotationCount());
        // Hapus dan masukkan kembali objek pada kedua tree.
        PutusanNarkotika first = records.get(0);
        bst.remove(first);
        avl.remove(first);
        System.out.println("Hapus " + first.getCaseId() + ": BST=" + bst.validateInvariant()
                + ", AVL=" + avl.validateInvariant());
        bst.add(first);
        avl.add(first);
        System.out.println("Restore: BST=" + bst.validateInvariant() + ", AVL=" + avl.validateInvariant());
    }

    /** Edge menunjukkan kemiripan jenis narkotika yang tercatat dalam objek. */
    public static Graph<String> buildGraph(DynamicArray<PutusanNarkotika> records) {
        Graph<String> graph = new Graph<>();
        for (int i = 0; i < records.size(); i++) graph.addVertex(records.get(i).getCaseId());
        for (int i = 0; i < records.size(); i++) {
            for (int j = i + 1; j < records.size(); j++) {
                PutusanNarkotika a = records.get(i);
                PutusanNarkotika b = records.get(j);
                if (sameDrugType(a, b)) {
                    int weight = Math.abs(a.getVonisBulan() - b.getVonisBulan());
                    graph.addEdge(a.getCaseId(), b.getCaseId(), weight);
                }
            }
        }
        return graph;
    }

    private static boolean sameDrugType(PutusanNarkotika a, PutusanNarkotika b) {
        for (String first : a.getJenisNarkotika().split(";")) {
            for (String second : b.getJenisNarkotika().split(";")) {
                if (!first.isBlank() && !first.strip().equalsIgnoreCase("TIDAK_DITEMUKAN")
                        && first.strip().equalsIgnoreCase(second.strip())) return true;
            }
        }
        return false;
    }

    private static void demoGraph(DynamicArray<PutusanNarkotika> records) {
        System.out.println("\n=== GRAPH: kemiripan jenis narkotika ===");
        Graph<String> graph = buildGraph(records);
        String start = records.get(records.size() - 1).getCaseId();
        System.out.print(graph);
        System.out.println("Mulai dari " + start);
        System.out.println("Urutan BFS: " + graph.bfs(start, true));
        System.out.println("Urutan DFS: " + graph.dfs(start, true));
        System.out.println("Invariant: " + graph.validateInvariant());
        demoKruskal(graph, records);
    }

    private static void demoKruskal(Graph<String> graph, DynamicArray<PutusanNarkotika> records) {
        System.out.println("\n=== KRUSKAL: bobot dari selisih vonis (bulan) ===");
        Graph.SpanningForest<String> result = graph.kruskal(true);
        String name = result.componentCount() == 1 ? "Minimum Spanning Tree" : "Minimum Spanning Forest";
        System.out.println("Hasil: " + name);
        System.out.println("Jumlah komponen: " + result.componentCount());
        System.out.println("Total bobot: " + result.totalWeight() + " bulan");

        Graph<String> forest = result.graph();
        DynamicArray<Graph.Edge<String>> selected = forest.edges();
        System.out.println("Edge terpilih (" + selected.size() + "):");
        for (int i = 0; i < selected.size(); i++) {
            Graph.Edge<String> edge = selected.get(i);
            System.out.printf("  %s -- %s (%d bulan)%n", edge.from(), edge.to(), edge.weight());
        }

        SimpleHashMap<String, Boolean> visited = new SimpleHashMap<>();
        int componentNumber = 0;
        for (int i = 0; i < records.size(); i++) {
            String caseId = records.get(i).getCaseId();
            if (visited.containsKey(caseId)) continue;
            DynamicArray<String> component = forest.bfs(caseId);
            for (int j = 0; j < component.size(); j++) visited.put(component.get(j), true);
            String note = component.size() == 1 ? " (terisolasi)" : "";
            System.out.println("Komponen " + ++componentNumber + ": " + component + note);
        }
    }

    private static DynamicArray<String> ids(DynamicArray<PutusanNarkotika> records) {
        DynamicArray<String> result = new DynamicArray<>();
        for (int i = 0; i < records.size(); i++) result.add(records.get(i).getCaseId());
        return result;
    }
}
