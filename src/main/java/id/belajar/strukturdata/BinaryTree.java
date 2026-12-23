package id.belajar.strukturdata;

import java.util.Objects;

/** Binary tree umum: setiap node memiliki paling banyak dua anak. */
public class BinaryTree<T> {
    protected static final class Node<T> {
        T value;
        Node<T> left, right;
        int height = 1;
        Node(T value) { this.value = value; }
    }

    protected Node<T> root;
    protected int size;

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    /** Mengisi posisi kosong pertama secara level-order, tanpa aturan pengurutan. */
    public boolean add(T value) {
        Node<T> node = new Node<>(Objects.requireNonNull(value));
        if (root == null) {
            root = node;
        } else {
            LinkedQueue<Node<T>> queue = new LinkedQueue<>();
            queue.enqueue(root);
            while (!queue.isEmpty()) {
                Node<T> current = queue.dequeue();
                if (current.left == null) {
                    current.left = node;
                    break;
                }
                if (current.right == null) {
                    current.right = node;
                    break;
                }
                queue.enqueue(current.left);
                queue.enqueue(current.right);
            }
        }
        size++;
        return true;
    }

    public boolean contains(T value) { return contains(root, value); }

    private boolean contains(Node<T> node, T value) {
        return node != null && (Objects.equals(node.value, value)
                || contains(node.left, value) || contains(node.right, value));
    }

    public int height() { return actualHeight(root); }

    protected int actualHeight(Node<T> node) {
        return node == null ? 0 : 1 + Math.max(actualHeight(node.left), actualHeight(node.right));
    }

    public DynamicArray<T> preOrder() {
        DynamicArray<T> result = new DynamicArray<>();
        preOrder(root, result);
        return result;
    }

    private void preOrder(Node<T> node, DynamicArray<T> result) {
        if (node == null) return;
        result.add(node.value);
        preOrder(node.left, result);
        preOrder(node.right, result);
    }

    public DynamicArray<T> inOrder() {
        DynamicArray<T> result = new DynamicArray<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node<T> node, DynamicArray<T> result) {
        if (node == null) return;
        inOrder(node.left, result);
        result.add(node.value);
        inOrder(node.right, result);
    }

    public DynamicArray<T> postOrder() {
        DynamicArray<T> result = new DynamicArray<>();
        postOrder(root, result);
        return result;
    }

    private void postOrder(Node<T> node, DynamicArray<T> result) {
        if (node == null) return;
        postOrder(node.left, result);
        postOrder(node.right, result);
        result.add(node.value);
    }

    public DynamicArray<T> levelOrder() {
        DynamicArray<T> result = new DynamicArray<>();
        if (root == null) return result;
        LinkedQueue<Node<T>> queue = new LinkedQueue<>();
        queue.enqueue(root);
        while (!queue.isEmpty()) {
            Node<T> node = queue.dequeue();
            result.add(node.value);
            if (node.left != null) queue.enqueue(node.left);
            if (node.right != null) queue.enqueue(node.right);
        }
        return result;
    }

    public boolean validateInvariant() { return preOrder().size() == size; }

    /** Tampilan cabang kiri dan kanan secara eksplisit. */
    public String treeView() {
        StringBuilder result = new StringBuilder();
        draw(root, "", "root: ", result);
        return result.toString();
    }

    private void draw(Node<T> node, String indent, String label, StringBuilder result) {
        if (node == null) return;
        result.append(indent).append(label).append(node.value).append('\n');
        draw(node.left, indent + "  ", "L: ", result);
        draw(node.right, indent + "  ", "R: ", result);
    }
}
