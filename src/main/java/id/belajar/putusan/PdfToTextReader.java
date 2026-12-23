package id.belajar.putusan;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Adapter PDF. Perintah Poppler dapat diatur lewat PDFTOTEXT_COMMAND. */
public final class PdfToTextReader {
    public PdfTextDocument read(Path pdf) throws IOException, InterruptedException {
        if (!Files.isRegularFile(pdf) || !pdf.toString().toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Bukan berkas PDF: " + pdf);
        }
        String command = System.getenv().getOrDefault("PDFTOTEXT_COMMAND", "pdftotext");
        Process process = new ProcessBuilder(command, "-layout", pdf.toAbsolutePath().toString(), "-")
                .redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        if (exitCode != 0) throw new IOException("pdftotext gagal (exit " + exitCode + "): " + output.strip());
        if (output.isBlank()) throw new IOException("PDF tidak menghasilkan teks; kemungkinan perlu OCR");
        String[] pages = output.split("\\f", -1);
        int length = pages.length;
        if (length > 1 && pages[length - 1].isBlank()) length--;
        String[] cleanPages = new String[length];
        System.arraycopy(pages, 0, cleanPages, 0, length);
        return new PdfTextDocument(cleanPages);
    }
}
