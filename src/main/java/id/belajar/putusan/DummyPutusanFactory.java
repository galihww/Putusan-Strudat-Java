package id.belajar.putusan;

import java.time.LocalDate;

/** Lima data fiktif untuk demonstrasi; bukan data putusan hukum sebenarnya. */
public final class DummyPutusanFactory {
    private DummyPutusanFactory() {}

    public static void pushFiveInto(PutusanStackRepository repository) {
        for (PutusanNarkotika putusan : createFive()) repository.push(putusan);
    }

    public static PutusanNarkotika[] createFive() {
        return new PutusanNarkotika[] {
            dummy("D001", "001/Pid.Sus-DUMMY/2026/PN Dmy", "PN Contoh Utara", "Sabu/Metamfetamina", 2.50, "Pasal 112 ayat (1)", 48, 36, 100_000_000L, 1),
            dummy("D002", "002/Pid.Sus-DUMMY/2026/PN Dmy", "PN Contoh Selatan", "Ganja", 125.00, "Pasal 111 ayat (1)", 60, 48, 120_000_000L, 2),
            dummy("D003", "003/Pid.Sus-DUMMY/2026/PN Dmy", "PN Contoh Timur", "Ekstasi/MDMA", 8.75, "Pasal 112 ayat (2)", 72, 60, 250_000_000L, 3),
            dummy("D004", "004/Pid.Sus-DUMMY/2026/PN Dmy", "PN Contoh Barat", "Sabu/Metamfetamina", 0.80, "Pasal 127 ayat (1)", 18, 12, 0L, 4),
            dummy("D005", "005/Pid.Sus-DUMMY/2026/PN Dmy", "PN Contoh Tengah", "Sabu/Metamfetamina; Ekstasi/MDMA", 49.39, "Pasal 114 ayat (2)", 84, 60, 250_000_000L, 5)
        };
    }

    private static PutusanNarkotika dummy(String id, String nomor, String court, String drug,
            double weight, String article, int demand, int verdict, long fine, int day) {
        return PutusanNarkotika.builder().caseId(id).nomorPerkara(nomor).pengadilan(court)
                .tanggalPutusan(LocalDate.of(2026, 4, day)).terdakwaKode("TERDAKWA-" + id)
                .jenisNarkotika(drug).beratBarangBuktiGram(weight).pasalDakwaan(article)
                .pasalTerbukti(article).tuntutanBulan(demand).vonisBulan(verdict).dendaRupiah(fine)
                .barangBukti("Data dummy barang bukti untuk latihan")
                .keadaanMemberatkan("Data dummy: tidak mendukung program pemberantasan narkotika")
                .keadaanMeringankan("Data dummy: bersikap sopan dan menyesali perbuatan")
                .sourcePages("DUMMY - tidak memiliki halaman sumber").perluVerifikasi(false).build();
    }
}
