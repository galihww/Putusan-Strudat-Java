package id.belajar.strukturdata;

import java.util.Comparator;
import java.util.Objects;

/** BST: nilai kiri lebih kecil dan kanan lebih besar menurut comparator. */
public class BinarySearchTree<T> extends BinaryTree<T> {
    private final Comparator<? super T> comparator;

    public BinarySearchTree(Comparator<? super T> comparator) {
        this.comparator = Objects.requireNonNull(comparator);
    }

    @Override public boolean add(T value) {
        Objects.requireNonNull(value);
        if (contains(value)) return false;
        root = insert(root, value);
        size++;
        return true;
    }

    private Node<T> insert(Node<T> node, T value) {
        if (node == null) return new Node<>(value);
        if (comparator.compare(value, node.value) < 0) node.left = insert(node.left, value);
        else node.right = insert(node.right, value);
        return afterChange(node);
    }

    public T find(T value) {
        Node<T> current = root;
        while (current != null) {
            int comparison = comparator.compare(value, current.value);
            if (comparison == 0) return current.value;
            current = comparison < 0 ? current.left : current.right;
        }
        return null;
    }

    @Override public boolean contains(T value) { return find(value) != null; }

    public boolean remove(T value) {
        if (!contains(value)) return false;
        root = delete(root, value);
        size--;
        return true;
    }

    private Node<T> delete(Node<T> node, T value) {
        int comparison = comparator.compare(value, node.value);
        if (comparison < 0) node.left = delete(node.left, value);
        else if (comparison > 0) node.right = delete(node.right, value);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node<T> successor = node.right;
            while (successor.left != null) successor = successor.left;
            node.value = successor.value;
            node.right = delete(node.right, successor.value);
        }
        return afterChange(node);
    }

    protected Node<T> afterChange(Node<T> node) {
        updateHeight(node);
        return node;
    }

    protected int storedHeight(Node<T> node) { return node == null ? 0 : node.height; }

    protected void updateHeight(Node<T> node) {
        node.height = 1 + Math.max(storedHeight(node.left), storedHeight(node.right));
    }

    @Override public int height() { return storedHeight(root); }

    @Override public boolean validateInvariant() {
        DynamicArray<T> sorted = inOrder();
        if (sorted.size() != size) return false;
        for (int i = 1; i < sorted.size(); i++) {
            if (comparator.compare(sorted.get(i - 1), sorted.get(i)) >= 0) return false;
        }
        return validateHeights(root) >= 0;
    }

    /** Mengembalikan -1 jika tinggi tersimpan atau invariant turunan salah. */
    protected int validateHeights(Node<T> node) {
        if (node == null) return 0;
        int left = validateHeights(node.left);
        int right = validateHeights(node.right);
        if (left < 0 || right < 0 || node.height != 1 + Math.max(left, right)) return -1;
        if (!validBalance(left, right)) return -1;
        return node.height;
    }

    protected boolean validBalance(int left, int right) { return true; }
}
