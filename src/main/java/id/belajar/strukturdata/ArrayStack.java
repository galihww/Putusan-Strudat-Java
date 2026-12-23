package id.belajar.strukturdata;

import java.util.EmptyStackException;

/** Stack memakai prinsip LIFO: elemen terakhir masuk adalah yang pertama keluar. */
public class ArrayStack<T> {
    private final DynamicArray<T> elements = new DynamicArray<>();

    public void push(T value) {
        elements.add(value);
    }

    public T pop() {
        ensureNotEmpty();
        return elements.remove(elements.size() - 1);
    }

    public T peek() {
        ensureNotEmpty();
        return elements.get(elements.size() - 1);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    /** Invariant stack mengikuti invariant array dinamis yang menjadi penyimpanannya. */
    public boolean validateInvariant() {
        return elements.validateInvariant();
    }

    private void ensureNotEmpty() {
        if (isEmpty()) {
            throw new EmptyStackException();
        }
    }

    @Override
    public String toString() {
        return "bottom " + elements + " top";
    }
}
