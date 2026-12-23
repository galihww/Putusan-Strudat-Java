package id.belajar.strukturdata;

import java.util.Arrays;
import java.util.Objects;

/**
 * Array dinamis: data disimpan berurutan di memori dan kapasitasnya
 * diperbesar otomatis ketika penuh.
 */
public class DynamicArray<T> {
    private static final int DEFAULT_CAPACITY = 4;

    private Object[] elements;
    private int size;

    public DynamicArray() {
        elements = new Object[DEFAULT_CAPACITY];
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return elements.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Menambah di belakang: O(1) rata-rata, O(n) saat resize.
    public void add(T value) {
        ensureCapacity(size + 1);
        elements[size++] = value;
    }

    // Menyisipkan nilai dan menggeser elemen di kanannya: O(n).
    public void add(int index, T value) {
        checkPositionIndex(index);
        ensureCapacity(size + 1);
        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = value;
        size++;
    }

    // Akses langsung berdasarkan indeks: O(1).
    public T get(int index) {
        checkElementIndex(index);
        return elementAt(index);
    }

    public T set(int index, T value) {
        checkElementIndex(index);
        T oldValue = elementAt(index);
        elements[index] = value;
        return oldValue;
    }

    // Menghapus lalu merapatkan elemen di sebelah kanan: O(n).
    public T remove(int index) {
        checkElementIndex(index);
        T removed = elementAt(index);
        int moved = size - index - 1;
        if (moved > 0) {
            System.arraycopy(elements, index + 1, elements, index, moved);
        }
        elements[--size] = null;
        return removed;
    }

    public int indexOf(T value) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(elements[i], value)) {
                return i;
            }
        }
        return -1;
    }

    public void clear() {
        Arrays.fill(elements, 0, size, null);
        size = 0;
    }

    /** Memeriksa invariant internal tanpa membuka array penyimpanan ke pemanggil. */
    public boolean validateInvariant() {
        if (elements == null || elements.length < DEFAULT_CAPACITY || size < 0 || size > elements.length) {
            return false;
        }
        for (int i = size; i < elements.length; i++) {
            if (elements[i] != null) {
                return false;
            }
        }
        return true;
    }

    private void ensureCapacity(int requiredCapacity) {
        if (requiredCapacity > elements.length) {
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
    }

    @SuppressWarnings("unchecked")
    private T elementAt(int index) {
        return (T) elements[index];
    }

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Indeks " + index + ", size " + size);
        }
    }

    private void checkPositionIndex(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Posisi " + index + ", size " + size);
        }
    }

    @Override
    public String toString() {
        return Arrays.toString(Arrays.copyOf(elements, size));
    }
}
