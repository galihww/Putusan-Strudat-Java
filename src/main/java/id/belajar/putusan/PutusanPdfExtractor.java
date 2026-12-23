package id.belajar.putusan;

import id.belajar.strukturdata.DynamicArray;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Ekstraktor heuristik: setiap hasil tetap berstatus perlu verifikasi manusia. */
public final class PutusanPdfExtractor {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_FORMAT = new DateTimeFormatterBuilder()
            .parseCaseInsensitive().appendPattern("d MMMM uuuu").toFormatter(INDONESIA);
    private final PdfToTextReader reader;

    public PutusanPdfExtractor() { this(new PdfToTextReader()); }
    public PutusanPdfExtractor(PdfToTextReader reader) { this.reader = reader; }

    public PutusanNarkotika extract(Path pdf) throws IOException, InterruptedException {
        PdfTextDocument document = reader.read(pdf);
        String text = normalize(document.allText().replaceAll("(?is)Disclaimer.*?Halaman\\s+\\d+", " "));
        String nomor = first(text, "(?i)(?:Putusan\\s+)?Nomor\\s+([0-9]+/Pid\\.Sus/[0-9]{4}/PN\\s+[A-Za-z]+)");
        if (nomor == null) throw new IllegalArgumentException("Nomor perkara tidak ditemukan pada " + pdf.getFileName());

        String tuntutanScope = section(text, "Setelah mendengar pembacaan tuntutan", "Menimbang, bahwa Terdakwa diajukan");
        String amarScope = sectionFromLast(text, "MENGADILI:", "Demikianlah diputuskan");
        String namaPengadilan = first(text, "(?i)Pengadilan Negeri\\s+([A-Za-z]+(?:\\s+[A-Za-z]+){0,2})\\s+yang mengadili");
        String pengadilan = namaPengadilan == null ? null : "Pengadilan Negeri " + namaPengadilan;
        LocalDate tanggal = parseDate(first(text,
                "(?i)putusan tersebut diucapkan.*?tanggal\\s+(\\d{1,2}\\s+[A-Za-z]+\\s+\\d{4})"));
        String pasalDakwaan = first(tuntutanScope,
                "(?i)melanggar\\s+(Pasal\\s+\\d+[^.]{0,180}?)(?:sebagaimana|\\.)");
        String pasalTerbukti = first(text,
                "(?i)Memperhatikan,\\s*(Pasal\\s+\\d+\\s+ayat\\s*\\([^)]*\\)(?:\\s+huruf\\s+[a-z])?)");
        String caseId = "P-" + String.format("%08X", nomor.hashCode());

        return PutusanNarkotika.builder()
                .caseId(caseId).nomorPerkara(nomor).pengadilan(pengadilan)
                .tanggalPutusan(tanggal).terdakwaKode("TERDAKWA-" + caseId.substring(caseId.length() - 4))
                .jenisNarkotika(detectDrugTypes(text))
                .beratBarangBuktiGram(sumUniqueNetWeights(amarScope.isBlank() ? text : amarScope))
                .pasalDakwaan(pasalDakwaan).pasalTerbukti(pasalTerbukti)
                .tuntutanBulan(prisonMonths(tuntutanScope)).vonisBulan(prisonMonths(amarScope))
                .dendaRupiah(money(first(amarScope, "(?i)pidana denda (?:sejumlah|sebesar)\\s*Rp\\.?\\s*([0-9.,]+)")))
                .barangBukti(cleanSnippet(section(amarScope, "barang bukti berupa", "Membebankan kepada Terdakwa"), 500))
                .keadaanMemberatkan(cleanSnippet(sectionFromLast(text, "Keadaan yang memberatkan:", "Keadaan yang meringankan:"), 260))
                .keadaanMeringankan(cleanSnippet(sectionFromLast(text, "Keadaan yang meringankan:", "Menimbang, bahwa oleh karena"), 260))
                .sourcePages(sourcePages(document)).perluVerifikasi(true).build();
    }

    private static String normalize(String value) {
        return value.replace('\u00a0', ' ').replaceAll("[ \\t]+", " ").replaceAll("\\R+", " ").strip();
    }

    private static String first(String text, String regex) {
        if (text == null) return null;
        Matcher matcher = Pattern.compile(regex).matcher(text);
        return matcher.find() ? matcher.group(1).replaceAll("\\s+", " ").strip() : null;
    }

    private static String section(String text, String start, String end) {
        if (text == null) return "";
        String lower = text.toLowerCase(INDONESIA);
        int from = lower.indexOf(start.toLowerCase(INDONESIA));
        if (from < 0) return "";
        int to = lower.indexOf(end.toLowerCase(INDONESIA), from + start.length());
        return text.substring(from, to < 0 ? text.length() : to);
    }

    private static String sectionFromLast(String text, String start, String end) {
        if (text == null) return "";
        String lower = text.toLowerCase(INDONESIA);
        int from = lower.lastIndexOf(start.toLowerCase(INDONESIA));
        if (from < 0) return "";
        int to = lower.indexOf(end.toLowerCase(INDONESIA), from + start.length());
        return text.substring(from, to < 0 ? text.length() : to);
    }

    private static int prisonMonths(String scope) {
        Matcher matcher = Pattern.compile(
                "(?i)pidana penjara selama\\s+(\\d+)\\s*\\([^)]*\\)\\s*(tahun|bulan)").matcher(scope);
        if (!matcher.find()) return 0;
        int value = Integer.parseInt(matcher.group(1));
        return matcher.group(2).equalsIgnoreCase("tahun") ? value * 12 : value;
    }

    private static long money(String raw) {
        if (raw == null) return 0;
        String digits = raw.replaceAll("[^0-9]", "");
        if ((raw.endsWith(",00") || raw.endsWith(".00")) && digits.length() > 2) {
            digits = digits.substring(0, digits.length() - 2);
        }
        return digits.isEmpty() ? 0 : Long.parseLong(digits);
    }

    private static double sumUniqueNetWeights(String scope) {
        Matcher matcher = Pattern.compile("(?i)berat netto\\s+(\\d+(?:[.,]\\d+)?)").matcher(scope);
        DynamicArray<Double> unique = new DynamicArray<>();
        while (matcher.find()) {
            double value = Double.parseDouble(matcher.group(1).replace(',', '.'));
            if (unique.indexOf(value) < 0) unique.add(value);
        }
        double total = 0;
        for (int i = 0; i < unique.size(); i++) total += unique.get(i);
        return Math.round(total * 100.0) / 100.0;
    }

    private static String detectDrugTypes(String text) {
        String lower = text.toLowerCase(INDONESIA);
        String result = "";
        if (lower.contains("sabu") || lower.contains("metamfetamina")) result = "Sabu/Metamfetamina";
        if (lower.contains("ekstasi") || lower.contains("exstasi") || lower.contains("mdma")) result = append(result, "Ekstasi/MDMA");
        if (lower.contains("ganja")) result = append(result, "Ganja");
        return result.isBlank() ? null : result;
    }

    private static String append(String current, String value) {
        return current.isBlank() ? value : current + "; " + value;
    }

    private static LocalDate parseDate(String raw) {
        if (raw == null) return null;
        try { return LocalDate.parse(raw, DATE_FORMAT); }
        catch (DateTimeParseException ignored) { return null; }
    }

    private static String cleanSnippet(String value, int maxLength) {
        if (value == null || value.isBlank()) return null;
        String clean = value.replaceAll("\\s+", " ").strip();
        return clean.length() <= maxLength ? clean : clean.substring(0, maxLength) + "...";
    }

    private static String sourcePages(PdfTextDocument document) {
        return "identitas=" + page(document, "Nomor ")
                + "; tuntutan=" + page(document, "pembacaan tuntutan")
                + "; pertimbangan=" + page(document, "Keadaan yang memberatkan")
                + "; amar=" + lastPage(document, "MENGADILI:");
    }

    private static String page(PdfTextDocument document, String keyword) {
        int page = document.firstPageContaining(keyword);
        return page < 0 ? "tidak ditemukan" : Integer.toString(page);
    }


    private static String lastPage(PdfTextDocument document, String keyword) {
        int page = document.lastPageContaining(keyword);
        return page < 0 ? "tidak ditemukan" : Integer.toString(page);
    }
}
