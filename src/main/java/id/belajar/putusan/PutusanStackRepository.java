package id.belajar.putusan;

import id.belajar.strukturdata.ArrayStack;

/** Repository yang menyimpan seluruh record pada stack buatan sendiri. */
public final class PutusanStackRepository {
    private final ArrayStack<PutusanNarkotika> data = new ArrayStack<>();
    public void push(PutusanNarkotika putusan) { data.push(putusan); }
    public PutusanNarkotika pop() { return data.pop(); }
    public PutusanNarkotika peek() { return data.peek(); }
    public int size() { return data.size(); }
    public boolean isEmpty() { return data.isEmpty(); }
    public boolean validateInvariant() { return data.validateInvariant(); }

    /** Pencarian O(n) yang memulihkan urutan bottom-to-top setelah selesai. */
    public PutusanNarkotika findByNomorPerkaraPreserve(String nomorPerkara) {
        ArrayStack<PutusanNarkotika> auxiliary = new ArrayStack<>();
        PutusanNarkotika found = null;
        while (!data.isEmpty()) {
            PutusanNarkotika current = data.pop();
            if (found == null && current.getNomorPerkara().equalsIgnoreCase(nomorPerkara)) found = current;
            auxiliary.push(current);
        }
        while (!auxiliary.isEmpty()) data.push(auxiliary.pop());
        return found;
    }

    public String visualisasi() { return data.toString(); }
}
