package id.belajar.putusan;

import id.belajar.strukturdata.*;
import java.util.Comparator;

public final class PutusanStructuresSelfTest {
    public static void main(String[] args) {
        PutusanNarkotika[] records = DummyPutusanFactory.createFive();
        LinkedQueue<PutusanNarkotika> queue = new LinkedQueue<>();
        for (PutusanNarkotika record : records) queue.enqueue(record);
        for (PutusanNarkotika record : records) {
            check(queue.peek() == record && queue.dequeue() == record, "FIFO");
            check(queue.validateInvariant(), "queue invariant");
        }
        check(queue.isEmpty(), "queue kosong");

        SimpleHashMap<String, Integer> map = new SimpleHashMap<>();
        check("Aa".hashCode() == "BB".hashCode(), "contoh collision");
        map.put("Aa", 1);
        map.put("BB", 2);
        for (int i = 0; i < 20; i++) map.put("X" + i, i);
        check(map.capacity() > 4 && map.get("Aa") == 1 && map.get("BB") == 2, "collision dan resize");
        check(map.put("Aa", 3) == 1 && map.size() == 22, "update key");
        check(map.remove("BB") == 2 && map.get("BB") == null && map.get("Aa") == 3, "hapus collision");
        check(map.validateInvariant(), "hashmap invariant");

        BinaryTree<PutusanNarkotika> binary = new BinaryTree<>();
        BinarySearchTree<PutusanNarkotika> bst = new BinarySearchTree<>(PutusanStructureDemo.BY_VONIS);
        AVLTree<PutusanNarkotika> avl = new AVLTree<>(PutusanStructureDemo.BY_VONIS);
        DynamicArray<PutusanNarkotika> data = new DynamicArray<>();
        for (PutusanNarkotika record : records) {
            data.add(record);
            binary.add(record);
            bst.add(record);
            avl.add(record);
        }
        check(binary.levelOrder().get(4) == records[4] && binary.validateInvariant(), "binary tree level order");
        check(bst.validateInvariant() && avl.validateInvariant(), "tree invariant");
        check(bst.inOrder().get(0) == records[3] && bst.size() == 5 && avl.size() == 5, "sort dan vonis sama");
        check(bst.find(records[2]) == records[2], "BST find");
        check(bst.remove(records[0]) && avl.remove(records[0]), "hapus node");
        check(bst.validateInvariant() && avl.validateInvariant(), "invariant setelah hapus");

        int[][] cases = {{3, 2, 1}, {1, 2, 3}, {3, 1, 2}, {1, 3, 2}};
        for (int[] values : cases) {
            AVLTree<Integer> tree = new AVLTree<>(Comparator.naturalOrder());
            for (int value : values) tree.add(value);
            check(tree.height() == 2 && tree.levelOrder().get(0) == 2 && tree.validateInvariant(), "LL/RR/LR/RL");
        }
        AVLTree<Integer> large = new AVLTree<>(Comparator.naturalOrder());
        for (int i = 0; i < 100; i++) large.add(i);
        check(large.validateInvariant() && large.height() <= 8, "AVL input terurut");
        for (int i = 0; i < 100; i++) {
            check(large.remove(i) && large.validateInvariant(), "AVL delete " + i);
        }
        check(large.isEmpty(), "AVL kosong");

        Graph<String> graph = PutusanStructureDemo.buildGraph(data);
        check(graph.bfs("D005").toString().equals("[D005, D001, D003, D004]"), "BFS putusan");
        check(graph.dfs("D005").toString().equals("[D005, D001, D004, D003]"), "DFS putusan");
        check(graph.bfs("D002").size() == 1, "vertex terisolasi");
        check(!graph.addEdge("D001", "D005"), "edge duplikat");
        check(graph.validateInvariant() && graph.removeEdge("D001", "D005") && graph.validateInvariant(), "edge simetris");
        System.out.println("SEMUA SELF-TEST STRUKTUR TAMBAHAN LULUS");
    }

    private static void check(boolean result, String message) {
        if (!result) throw new AssertionError(message);
    }
}
