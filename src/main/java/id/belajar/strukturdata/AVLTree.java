package id.belajar.strukturdata;

import java.util.Comparator;

/** BST seimbang: selisih tinggi kedua subtree setiap node paling banyak satu. */
public final class AVLTree<T> extends BinarySearchTree<T> {
    private int rotations;

    public AVLTree(Comparator<? super T> comparator) { super(comparator); }

    public int rotationCount() { return rotations; }

    private int balance(Node<T> node) {
        return storedHeight(node.left) - storedHeight(node.right);
    }

    @Override protected Node<T> afterChange(Node<T> node) {
        updateHeight(node);
        if (balance(node) > 1) {
            // LR: rotasi kiri pada anak kiri, lalu rotasi kanan.
            if (balance(node.left) < 0) node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance(node) < -1) {
            // RL: rotasi kanan pada anak kanan, lalu rotasi kiri.
            if (balance(node.right) > 0) node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node<T> rotateRight(Node<T> oldRoot) {
        Node<T> newRoot = oldRoot.left;
        oldRoot.left = newRoot.right;
        newRoot.right = oldRoot;
        updateHeight(oldRoot);
        updateHeight(newRoot);
        rotations++;
        return newRoot;
    }

    private Node<T> rotateLeft(Node<T> oldRoot) {
        Node<T> newRoot = oldRoot.right;
        oldRoot.right = newRoot.left;
        newRoot.left = oldRoot;
        updateHeight(oldRoot);
        updateHeight(newRoot);
        rotations++;
        return newRoot;
    }

    @Override protected boolean validBalance(int left, int right) {
        return Math.abs(left - right) <= 1;
    }
}
