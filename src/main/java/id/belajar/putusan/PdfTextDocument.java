package id.belajar.putusan;

/** Teks PDF yang tetap dipisahkan per halaman agar provenance dapat dicatat. */
public final class PdfTextDocument {
    private final String[] pages;
    public PdfTextDocument(String[] pages) { this.pages = pages.clone(); }
    public int pageCount() { return pages.length; }
    public String page(int oneBasedPage) { return pages[oneBasedPage - 1]; }
    public String allText() { return String.join("\n", pages); }
    public int firstPageContaining(String keyword) {
        String needle = keyword.toLowerCase();
        for (int i = 0; i < pages.length; i++) {
            if (pages[i].toLowerCase().contains(needle)) return i + 1;
        }
        return -1;
    }

    public int lastPageContaining(String keyword) {
        String needle = keyword.toLowerCase();
        for (int i = pages.length - 1; i >= 0; i--) {
            if (pages[i].toLowerCase().contains(needle)) return i + 1;
        }
        return -1;
    }
}
