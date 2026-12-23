package id.belajar.strukturdata;

import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Singly linked list: setiap Node menyimpan data dan referensi ke Node berikutnya.
 */
public class SinglyLinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    private static final class Node<T> {
        private final T data;
        private Node<T> next;

        private Node(T data) {
            this.data = data;
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Mengubah head saja: O(1).
    public void addFirst(T value) {
        Node<T> node = new Node<>(value);
        node.next = head;
        head = node;
        if (tail == null) {
            tail = node;
        }
        size++;
    }

    // Karena menyimpan tail, penambahan di belakang adalah O(1).
    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    public T getFirst() {
        ensureNotEmpty();
        return head.data;
    }

    public T getLast() {
        ensureNotEmpty();
        return tail.data;
    }

    // Harus berjalan dari head menuju indeks: O(n).
    public T get(int index) {
        return nodeAt(index).data;
    }

    public T removeFirst() {
        ensureNotEmpty();
        T removed = head.data;
        head = head.next;
        size--;
        if (size == 0) {
            tail = null;
        }
        return removed;
    }

    public T removeLast() {
        ensureNotEmpty();
        if (size == 1) {
            return removeFirst();
        }

        Node<T> beforeTail = nodeAt(size - 2);
        T removed = tail.data;
        beforeTail.next = null;
        tail = beforeTail;
        size--;
        return removed;
    }

    public boolean remove(T value) {
        Node<T> previous = null;
        Node<T> current = head;

        while (current != null) {
            if (Objects.equals(current.data, value)) {
                if (previous == null) {
                    removeFirst();
                } else {
                    previous.next = current.next;
                    if (current == tail) {
                        tail = previous;
                    }
                    size--;
                }
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    private Node<T> nodeAt(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Indeks " + index + ", size " + size);
        }
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current;
    }

    private void ensureNotEmpty() {
        if (isEmpty()) {
            throw new NoSuchElementException("Linked list kosong");
        }
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("head -> ");
        Node<T> current = head;
        while (current != null) {
            result.append(current.data).append(" -> ");
            current = current.next;
        }
        return result.append("null").toString();
    }
}
