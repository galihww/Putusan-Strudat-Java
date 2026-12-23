package id.belajar.strukturdata;

import id.belajar.putusan.DummyPutusanFactory;
import id.belajar.putusan.PutusanNarkotika;
import id.belajar.putusan.PutusanPdfExtractor;
import id.belajar.putusan.PutusanStackRepository;
import id.belajar.putusan.PutusanStructureDemo;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        PutusanStackRepository repository = new PutusanStackRepository();
        DynamicArray<PutusanNarkotika> records = new DynamicArray<>();
        if (args.length == 0 || (args.length == 1 && args[0].equals("--dummy"))) {
            for (PutusanNarkotika putusan : DummyPutusanFactory.createFive()) {
                records.add(putusan);
                repository.push(putusan);
            }
            System.out.println("Mode dummy: 5 putusan fiktif dimuat.");
        } else {
            loadPdfs(args, repository, records);
        }

        if (repository.isEmpty()) {
            System.err.println("Tidak ada putusan yang berhasil dimuat.");
            System.exit(1);
        }
        System.out.println("Jumlah data       : " + repository.size());
        System.out.println("Invariant valid   : " + repository.validateInvariant());
        System.out.println("Isi stack         : " + repository.visualisasi());
        PutusanNarkotika topBeforeSearch = repository.peek();
        PutusanNarkotika found = repository.findByNomorPerkaraPreserve(topBeforeSearch.getNomorPerkara());
        System.out.println("Hasil pencarian   : " + (found == null ? "tidak ditemukan" : found.ringkasan()));
        System.out.println("Top tetap sama    : " + repository.peek().equals(topBeforeSearch));
        System.out.println("Pop (LIFO)        : " + repository.pop().ringkasan());
        System.out.println("Jumlah setelah pop: " + repository.size());
        PutusanStructureDemo.run(records);
    }

    private static void loadPdfs(String[] paths, PutusanStackRepository repository,
                                 DynamicArray<PutusanNarkotika> records) {
        PutusanPdfExtractor extractor = new PutusanPdfExtractor();
        for (String value : paths) {
            try {
                PutusanNarkotika putusan = extractor.extract(Path.of(value));
                if (records.indexOf(putusan) >= 0) {
                    System.out.println("Putusan duplikat dilewati: " + putusan.getCaseId());
                    continue;
                }
                records.add(putusan);
                repository.push(putusan);
                System.out.println("Berhasil ekstrak  : " + putusan.ringkasan());
                System.out.println("--- atribut hasil ekstraksi ---\n" + putusan.detail());
            } catch (Exception exception) {
                System.err.println("Gagal " + value + ": " + exception.getMessage());
            }
        }
    }
}
