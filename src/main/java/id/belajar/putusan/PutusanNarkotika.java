package id.belajar.putusan;

import java.time.LocalDate;
import java.util.Objects;

/** Satu record putusan sesuai skema minimum panduan UTS. */
public final class PutusanNarkotika {
    private final String caseId;
    private final String nomorPerkara;
    private final String pengadilan;
    private final LocalDate tanggalPutusan;
    private final String terdakwaKode;
    private final String jenisNarkotika;
    private final double beratBarangBuktiGram;
    private final String pasalDakwaan;
    private final String pasalTerbukti;
    private final int tuntutanBulan;
    private final int vonisBulan;
    private final long dendaRupiah;
    private final String barangBukti;
    private final String keadaanMemberatkan;
    private final String keadaanMeringankan;
    private final String sourcePages;
    private final boolean perluVerifikasi;

    private PutusanNarkotika(Builder b) {
        caseId = required(b.caseId, "caseId");
        nomorPerkara = required(b.nomorPerkara, "nomorPerkara");
        pengadilan = valueOrUnknown(b.pengadilan);
        tanggalPutusan = b.tanggalPutusan;
        terdakwaKode = required(b.terdakwaKode, "terdakwaKode");
        jenisNarkotika = valueOrUnknown(b.jenisNarkotika);
        beratBarangBuktiGram = b.beratBarangBuktiGram;
        pasalDakwaan = valueOrUnknown(b.pasalDakwaan);
        pasalTerbukti = valueOrUnknown(b.pasalTerbukti);
        tuntutanBulan = b.tuntutanBulan;
        vonisBulan = b.vonisBulan;
        dendaRupiah = b.dendaRupiah;
        barangBukti = valueOrUnknown(b.barangBukti);
        keadaanMemberatkan = valueOrUnknown(b.keadaanMemberatkan);
        keadaanMeringankan = valueOrUnknown(b.keadaanMeringankan);
        sourcePages = valueOrUnknown(b.sourcePages);
        perluVerifikasi = b.perluVerifikasi;
        if (beratBarangBuktiGram < 0 || tuntutanBulan < 0 || vonisBulan < 0 || dendaRupiah < 0) {
            throw new IllegalArgumentException("Nilai numerik tidak boleh negatif");
        }
    }

    private static String required(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " wajib diisi");
        return value.trim();
    }

    private static String valueOrUnknown(String value) {
        return value == null || value.isBlank() ? "TIDAK_DITEMUKAN" : value.trim();
    }

    public String getCaseId() { return caseId; }
    public String getNomorPerkara() { return nomorPerkara; }
    public String getPengadilan() { return pengadilan; }
    public LocalDate getTanggalPutusan() { return tanggalPutusan; }
    public String getTerdakwaKode() { return terdakwaKode; }
    public String getJenisNarkotika() { return jenisNarkotika; }
    public double getBeratBarangBuktiGram() { return beratBarangBuktiGram; }
    public String getPasalDakwaan() { return pasalDakwaan; }
    public String getPasalTerbukti() { return pasalTerbukti; }
    public int getTuntutanBulan() { return tuntutanBulan; }
    public int getVonisBulan() { return vonisBulan; }
    public long getDendaRupiah() { return dendaRupiah; }
    public String getBarangBukti() { return barangBukti; }
    public String getKeadaanMemberatkan() { return keadaanMemberatkan; }
    public String getKeadaanMeringankan() { return keadaanMeringankan; }
    public String getSourcePages() { return sourcePages; }
    public boolean isPerluVerifikasi() { return perluVerifikasi; }

    public String ringkasan() {
        return caseId + " | " + nomorPerkara + " | " + pengadilan
                + " | " + jenisNarkotika + " | vonis " + vonisBulan + " bulan";
    }

    public String detail() {
        return "caseId=" + caseId
                + "\nnomorPerkara=" + nomorPerkara
                + "\npengadilan=" + pengadilan
                + "\ntanggalPutusan=" + (tanggalPutusan == null ? "TIDAK_DITEMUKAN" : tanggalPutusan)
                + "\nterdakwaKode=" + terdakwaKode
                + "\njenisNarkotika=" + jenisNarkotika
                + "\nberatBarangBuktiGram=" + beratBarangBuktiGram
                + "\npasalDakwaan=" + pasalDakwaan
                + "\npasalTerbukti=" + pasalTerbukti
                + "\ntuntutanBulan=" + tuntutanBulan
                + "\nvonisBulan=" + vonisBulan
                + "\ndendaRupiah=" + dendaRupiah
                + "\nbarangBukti=" + barangBukti
                + "\nkeadaanMemberatkan=" + keadaanMemberatkan
                + "\nkeadaanMeringankan=" + keadaanMeringankan
                + "\nsourcePages=" + sourcePages
                + "\nperluVerifikasi=" + perluVerifikasi;
    }

    @Override public String toString() { return ringkasan(); }
    @Override public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof PutusanNarkotika that && caseId.equals(that.caseId);
    }
    @Override public int hashCode() { return Objects.hash(caseId); }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String caseId, nomorPerkara, pengadilan, terdakwaKode, jenisNarkotika;
        private String pasalDakwaan, pasalTerbukti, barangBukti, keadaanMemberatkan;
        private String keadaanMeringankan, sourcePages;
        private LocalDate tanggalPutusan;
        private double beratBarangBuktiGram;
        private int tuntutanBulan, vonisBulan;
        private long dendaRupiah;
        private boolean perluVerifikasi;

        public Builder caseId(String v) { caseId = v; return this; }
        public Builder nomorPerkara(String v) { nomorPerkara = v; return this; }
        public Builder pengadilan(String v) { pengadilan = v; return this; }
        public Builder tanggalPutusan(LocalDate v) { tanggalPutusan = v; return this; }
        public Builder terdakwaKode(String v) { terdakwaKode = v; return this; }
        public Builder jenisNarkotika(String v) { jenisNarkotika = v; return this; }
        public Builder beratBarangBuktiGram(double v) { beratBarangBuktiGram = v; return this; }
        public Builder pasalDakwaan(String v) { pasalDakwaan = v; return this; }
        public Builder pasalTerbukti(String v) { pasalTerbukti = v; return this; }
        public Builder tuntutanBulan(int v) { tuntutanBulan = v; return this; }
        public Builder vonisBulan(int v) { vonisBulan = v; return this; }
        public Builder dendaRupiah(long v) { dendaRupiah = v; return this; }
        public Builder barangBukti(String v) { barangBukti = v; return this; }
        public Builder keadaanMemberatkan(String v) { keadaanMemberatkan = v; return this; }
        public Builder keadaanMeringankan(String v) { keadaanMeringankan = v; return this; }
        public Builder sourcePages(String v) { sourcePages = v; return this; }
        public Builder perluVerifikasi(boolean v) { perluVerifikasi = v; return this; }
        public PutusanNarkotika build() { return new PutusanNarkotika(this); }
    }
}
