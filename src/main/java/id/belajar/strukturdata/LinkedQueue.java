package id.belajar.strukturdata;

import java.util.NoSuchElementException;

/** Queue memakai prinsip FIFO: elemen pertama masuk adalah yang pertama keluar. */
public class LinkedQueue<T> {
    private Node<T> front;
    private Node<T> rear;
    private int size;

    private static final class Node<T> {
        private final T data;
        private Node<T> next;

        private Node(T data) {
            this.data = data;
        }
    }

    // Masuk dari belakang (rear): O(1).
    public void enqueue(T value) {
        Node<T> node = new Node<>(value);
        if (rear == null) {
            front = rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    // Keluar dari depan (front): O(1).
    public T dequeue() {
        ensureNotEmpty();
        T removed = front.data;
        front = front.next;
        size--;
        if (front == null) {
            rear = null;
        }
        return removed;
    }

    public T peek() {
        ensureNotEmpty();
        return front.data;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean validateInvariant() {
        if (size == 0) return front == null && rear == null;
        int count = 0;
        Node<T> last = null;
        for (Node<T> node = front; node != null; node = node.next) {
            if (++count > size) return false;
            last = node;
        }
        return count == size && last == rear && rear.next == null;
    }

    private void ensureNotEmpty() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue kosong");
        }
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("front <- ");
        Node<T> current = front;
        while (current != null) {
            result.append(current.data);
            if (current.next != null) {
                result.append(" <- ");
            }
            current = current.next;
        }
        return result.append(" <- rear").toString();
    }
}
