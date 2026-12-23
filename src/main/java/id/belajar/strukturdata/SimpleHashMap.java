package id.belajar.strukturdata;

import java.util.Objects;

/** Hash table dengan separate chaining. Key dan value tidak boleh null. */
public final class SimpleHashMap<K, V> {
    private static final double MAX_LOAD = 0.75;
    private Entry<K, V>[] buckets = newBuckets(4);
    private int size;

    private static final class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    @SuppressWarnings("unchecked")
    private static <K, V> Entry<K, V>[] newBuckets(int capacity) {
        return (Entry<K, V>[]) new Entry<?, ?>[capacity];
    }

    public int size() { return size; }
    public int capacity() { return buckets.length; }
    public int bucketIndex(K key) {
        return Math.floorMod(Objects.requireNonNull(key).hashCode(), buckets.length);
    }

    public V put(K key, V value) {
        Objects.requireNonNull(value);
        Entry<K, V> existing = find(key);
        if (existing != null) {
            V old = existing.value;
            existing.value = value;
            return old;
        }
        if (size + 1 > buckets.length * MAX_LOAD) resize();
        int index = bucketIndex(key);
        buckets[index] = new Entry<>(key, value, buckets[index]);
        size++;
        return null;
    }

    public V get(K key) {
        Entry<K, V> entry = find(key);
        return entry == null ? null : entry.value;
    }

    public boolean containsKey(K key) { return find(key) != null; }

    private Entry<K, V> find(K key) {
        for (Entry<K, V> entry = buckets[bucketIndex(key)]; entry != null; entry = entry.next) {
            if (entry.key.equals(key)) return entry;
        }
        return null;
    }

    public V remove(K key) {
        int index = bucketIndex(key);
        Entry<K, V> previous = null;
        for (Entry<K, V> entry = buckets[index]; entry != null; entry = entry.next) {
            if (entry.key.equals(key)) {
                if (previous == null) buckets[index] = entry.next;
                else previous.next = entry.next;
                size--;
                return entry.value;
            }
            previous = entry;
        }
        return null;
    }

    private void resize() {
        Entry<K, V>[] old = buckets;
        buckets = newBuckets(old.length * 2);
        for (Entry<K, V> head : old) {
            while (head != null) {
                Entry<K, V> next = head.next;
                int index = bucketIndex(head.key);
                head.next = buckets[index];
                buckets[index] = head;
                head = next;
            }
        }
    }

    public boolean validateInvariant() {
        int count = 0;
        for (int i = 0; i < buckets.length; i++) {
            for (Entry<K, V> entry = buckets[i]; entry != null; entry = entry.next) {
                if (++count > size || bucketIndex(entry.key) != i) return false;
                if (find(entry.key) != entry) return false;
            }
        }
        return count == size;
    }

    public String bucketView() {
        StringBuilder view = new StringBuilder();
        for (int i = 0; i < buckets.length; i++) {
            view.append('[').append(i).append("] ");
            for (Entry<K, V> entry = buckets[i]; entry != null; entry = entry.next) {
                view.append(entry.key).append(" -> ");
            }
            view.append("null\n");
        }
        return view.toString();
    }
}
