package id.belajar.putusan;

/** Pengujian tanpa framework eksternal agar dapat dijalankan hanya dengan JDK. */
public final class PutusanStackSelfTest {
    public static void main(String[] args) {
        PutusanStackRepository repository = new PutusanStackRepository();
        DummyPutusanFactory.pushFiveInto(repository);
        check(repository.size() == 5, "lima data dummy harus dimuat");
        check(repository.validateInvariant(), "invariant harus valid");
        PutusanNarkotika top = repository.peek();
        check(repository.findByNomorPerkaraPreserve(top.getNomorPerkara()) != null, "nomor harus ditemukan");
        check(repository.peek().equals(top), "pencarian tidak boleh mengubah top");
        check(repository.size() == 5, "pencarian tidak boleh mengubah size");
        check(repository.findByNomorPerkaraPreserve("TIDAK-ADA") == null, "data asing tidak ditemukan");
        check(repository.peek().equals(top), "pencarian gagal juga menjaga urutan");
        check(repository.pop().equals(top), "pop harus mengikuti LIFO");
        check(repository.size() == 4, "size berkurang setelah pop");
        System.out.println("SEMUA SELF-TEST LULUS");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
