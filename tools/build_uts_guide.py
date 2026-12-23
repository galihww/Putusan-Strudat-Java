from __future__ import annotations

import argparse
import shutil
from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_ALIGN_VERTICAL, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK, WD_LINE_SPACING
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Inches, Pt, RGBColor


OUTPUT = Path("output/Panduan_UTS_Struktur_Data_Putusan_Narkotika.docx")

NAVY = "234F7D"
PALE_BLUE = "EAF1F8"
LIGHT_GRAY = "F5F6F7"
BORDER = "D9D9D9"
BLACK = RGBColor(0, 0, 0)


def set_cell_shading(cell, fill: str) -> None:
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_borders(cell, color: str = BORDER, size: str = "6") -> None:
    tc_pr = cell._tc.get_or_add_tcPr()
    borders = tc_pr.find(qn("w:tcBorders"))
    if borders is None:
        borders = OxmlElement("w:tcBorders")
        tc_pr.append(borders)
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        tag = qn(f"w:{edge}")
        element = borders.find(tag)
        if element is None:
            element = OxmlElement(f"w:{edge}")
            borders.append(element)
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), size)
        element.set(qn("w:color"), color)


def set_cell_margins(cell, top=100, start=120, bottom=100, end=120) -> None:
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    tc_mar = tc_pr.first_child_found_in("w:tcMar")
    if tc_mar is None:
        tc_mar = OxmlElement("w:tcMar")
        tc_pr.append(tc_mar)
    for m, value in (("top", top), ("start", start), ("bottom", bottom), ("end", end)):
        node = tc_mar.find(qn(f"w:{m}"))
        if node is None:
            node = OxmlElement(f"w:{m}")
            tc_mar.append(node)
        node.set(qn("w:w"), str(value))
        node.set(qn("w:type"), "dxa")


def set_repeat_table_header(row) -> None:
    tr_pr = row._tr.get_or_add_trPr()
    tbl_header = OxmlElement("w:tblHeader")
    tbl_header.set(qn("w:val"), "true")
    tr_pr.append(tbl_header)


def prevent_row_split(row) -> None:
    tr_pr = row._tr.get_or_add_trPr()
    cant_split = OxmlElement("w:cantSplit")
    cant_split.set(qn("w:val"), "true")
    tr_pr.append(cant_split)


def set_keep_with_next(paragraph) -> None:
    paragraph.paragraph_format.keep_with_next = True


def add_page_number(paragraph) -> None:
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    label_run = paragraph.add_run("Halaman ")
    label_run.font.size = Pt(9)
    field_run = paragraph.add_run()
    field_run.font.size = Pt(9)
    fld_char1 = OxmlElement("w:fldChar")
    fld_char1.set(qn("w:fldCharType"), "begin")
    instr_text = OxmlElement("w:instrText")
    instr_text.set(qn("xml:space"), "preserve")
    instr_text.text = " PAGE "
    fld_char2 = OxmlElement("w:fldChar")
    fld_char2.set(qn("w:fldCharType"), "end")
    field_run._r.append(fld_char1)
    field_run._r.append(instr_text)
    field_run._r.append(fld_char2)


def add_heading(doc, text: str, level: int = 1):
    p = doc.add_paragraph(style=f"Heading {level}")
    p.add_run(text)
    set_keep_with_next(p)
    return p


def add_body(doc, text: str, bold_lead: str | None = None):
    p = doc.add_paragraph(style="Body Text")
    if bold_lead and text.startswith(bold_lead):
        p.add_run(bold_lead).bold = True
        p.add_run(text[len(bold_lead):])
    else:
        p.add_run(text)
    return p


def add_bullets(doc, items, level=0):
    for item in items:
        p = doc.add_paragraph(style="List Bullet" if level == 0 else "List Bullet 2")
        p.add_run(item)


def add_numbered(doc, items):
    for number, item in enumerate(items, 1):
        p = doc.add_paragraph(style="Body Text")
        p.paragraph_format.left_indent = Cm(0.65)
        p.paragraph_format.first_line_indent = Cm(-0.65)
        p.paragraph_format.space_after = Pt(3)
        p.add_run(f"{number}.  ").bold = True
        p.add_run(item)


def add_table(doc, headers, rows, widths=None, font_size=9):
    table = doc.add_table(rows=1, cols=len(headers))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = False
    table.style = "Table Grid"
    hdr = table.rows[0]
    set_repeat_table_header(hdr)
    prevent_row_split(hdr)
    for idx, header in enumerate(headers):
        cell = hdr.cells[idx]
        cell.text = header
        set_cell_shading(cell, NAVY)
        cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
        set_cell_borders(cell)
        set_cell_margins(cell)
        if widths:
            cell.width = Cm(widths[idx])
        for p in cell.paragraphs:
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p.paragraph_format.space_after = Pt(0)
            for r in p.runs:
                r.bold = True
                r.font.color.rgb = RGBColor(255, 255, 255)
                r.font.size = Pt(font_size)
    for row_idx, values in enumerate(rows):
        row = table.add_row()
        prevent_row_split(row)
        for col_idx, value in enumerate(values):
            cell = row.cells[col_idx]
            cell.text = str(value)
            cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
            set_cell_borders(cell)
            set_cell_margins(cell)
            if row_idx % 2 == 1:
                set_cell_shading(cell, PALE_BLUE)
            if widths:
                cell.width = Cm(widths[col_idx])
            for p in cell.paragraphs:
                p.paragraph_format.space_after = Pt(0)
                p.paragraph_format.line_spacing = 1.05
                if col_idx == 0 and len(headers) > 2:
                    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
                for r in p.runs:
                    r.font.size = Pt(font_size)
    doc.add_paragraph().paragraph_format.space_after = Pt(0)
    return table


def add_code_block(doc, lines):
    table = doc.add_table(rows=1, cols=1)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    cell = table.cell(0, 0)
    set_cell_shading(cell, LIGHT_GRAY)
    set_cell_borders(cell)
    set_cell_margins(cell, top=150, start=180, bottom=150, end=180)
    p = cell.paragraphs[0]
    p.paragraph_format.space_after = Pt(0)
    for i, line in enumerate(lines):
        run = p.add_run(line)
        run.font.name = "Consolas"
        run._element.get_or_add_rPr().rFonts.set(qn("w:ascii"), "Consolas")
        run._element.get_or_add_rPr().rFonts.set(qn("w:hAnsi"), "Consolas")
        run.font.size = Pt(9)
        if i < len(lines) - 1:
            run.add_break()
    doc.add_paragraph().paragraph_format.space_after = Pt(0)


def configure_styles(doc) -> None:
    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Aptos"
    normal._element.rPr.rFonts.set(qn("w:ascii"), "Aptos")
    normal._element.rPr.rFonts.set(qn("w:hAnsi"), "Aptos")
    normal.font.size = Pt(10.5)
    normal.font.color.rgb = BLACK
    normal.paragraph_format.space_after = Pt(6)
    normal.paragraph_format.line_spacing = 1.12

    body = styles["Body Text"]
    body.font.name = "Aptos"
    body._element.rPr.rFonts.set(qn("w:ascii"), "Aptos")
    body._element.rPr.rFonts.set(qn("w:hAnsi"), "Aptos")
    body.font.size = Pt(10.5)
    body.font.color.rgb = BLACK
    body.paragraph_format.space_after = Pt(6)
    body.paragraph_format.line_spacing = 1.12

    title = styles["Title"]
    title.font.name = "Aptos Display"
    title._element.rPr.rFonts.set(qn("w:ascii"), "Aptos Display")
    title._element.rPr.rFonts.set(qn("w:hAnsi"), "Aptos Display")
    title.font.size = Pt(26)
    title.font.bold = True
    title.font.color.rgb = BLACK
    title.paragraph_format.space_after = Pt(10)
    title.paragraph_format.keep_with_next = True
    title_ppr = title._element.get_or_add_pPr()
    title_border = title_ppr.find(qn("w:pBdr"))
    if title_border is not None:
        title_ppr.remove(title_border)

    for name, size, before, after in (("Heading 1", 16, 14, 6), ("Heading 2", 13, 10, 4), ("Heading 3", 11, 8, 3)):
        style = styles[name]
        style.font.name = "Aptos Display"
        style._element.rPr.rFonts.set(qn("w:ascii"), "Aptos Display")
        style._element.rPr.rFonts.set(qn("w:hAnsi"), "Aptos Display")
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = BLACK
        style.paragraph_format.space_before = Pt(before)
        style.paragraph_format.space_after = Pt(after)
        style.paragraph_format.keep_with_next = True

    for name in ("List Bullet", "List Bullet 2", "List Number"):
        style = styles[name]
        style.font.name = "Aptos"
        style.font.size = Pt(10.5)
        style.font.color.rgb = BLACK
        style.paragraph_format.space_after = Pt(3)
        style.paragraph_format.line_spacing = 1.08


def clear_body(doc) -> None:
    body = doc._element.body
    for child in list(body):
        if child.tag != qn("w:sectPr"):
            body.remove(child)


def build(reference: Path) -> None:
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(reference, OUTPUT)
    doc = Document(OUTPUT)
    clear_body(doc)
    configure_styles(doc)

    section = doc.sections[0]
    section.top_margin = Cm(2.5)
    section.bottom_margin = Cm(2.5)
    section.left_margin = Cm(2.5)
    section.right_margin = Cm(2.5)
    footer = section.footer
    footer_p = footer.paragraphs[0]
    footer_p.clear()
    add_page_number(footer_p)

    # Cover
    for _ in range(2):
        doc.add_paragraph()
    p = doc.add_paragraph(style="Title")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.add_run("Panduan Penugasan Pengganti Ujian Tengah Semester")
    p2 = doc.add_paragraph()
    p2.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p2.add_run("Struktur Data dengan Java")
    r.bold = True
    r.font.size = Pt(18)
    r.font.color.rgb = BLACK
    p3 = doc.add_paragraph()
    p3.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p3.add_run("Semester Ganjil 2026 2027")
    r.italic = True
    r.font.size = Pt(12)
    p3.paragraph_format.space_after = Pt(30)

    cover_table = doc.add_table(rows=1, cols=1)
    cover_table.alignment = WD_TABLE_ALIGNMENT.CENTER
    cover_table.autofit = False
    cell = cover_table.cell(0, 0)
    cell.width = Cm(16)
    set_cell_shading(cell, NAVY)
    set_cell_margins(cell, top=420, start=300, bottom=420, end=300)
    cp = cell.paragraphs[0]
    cp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    cr = cp.add_run("ANALISIS PUTUSAN PENGADILAN NARKOTIKA\nDENGAN STRUKTUR DATA BUATAN SENDIRI")
    cr.bold = True
    cr.font.size = Pt(17)
    cr.font.color.rgb = RGBColor(255, 255, 255)
    doc.add_paragraph()

    metadata = [
        ("Mata kuliah", "Struktur Data"),
        ("Bahasa", "Java JDK 17 atau lebih baru"),
        ("Dataset", "50 putusan pengadilan narkotika per kelompok"),
        ("Kelompok", "3 sampai 4 mahasiswa"),
        ("Pengumpulan", "Repository GitHub dan release tag final"),
        ("Struktur utama", "Array, linked list, stack, atau queue"),
    ]
    mt = doc.add_table(rows=len(metadata), cols=2)
    mt.alignment = WD_TABLE_ALIGNMENT.CENTER
    mt.autofit = False
    for i, (label, value) in enumerate(metadata):
        mt.cell(i, 0).width = Cm(4.2)
        mt.cell(i, 1).width = Cm(10.8)
        mt.cell(i, 0).text = label
        mt.cell(i, 1).text = value
        for c in mt.rows[i].cells:
            c.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
            set_cell_margins(c, top=80, bottom=80)
            for pp in c.paragraphs:
                pp.paragraph_format.space_after = Pt(0)
        mt.cell(i, 0).paragraphs[0].runs[0].bold = True
    doc.add_page_break()

    add_heading(doc, "1 Deskripsi Penugasan", 1)
    add_body(doc, "Penugasan ini menggantikan Ujian Tengah Semester. Setiap kelompok membangun aplikasi Java berorientasi objek yang menyimpan dan mengolah 50 putusan pengadilan narkotika menggunakan satu struktur data utama yang dipilih sendiri. Struktur utama harus dibuat dari nol dan tidak boleh digantikan oleh implementasi koleksi bawaan Java.")
    add_body(doc, "Hasil akhir dinilai dari ketepatan representasi data, kebenaran operasi struktur data, kemampuan menjelaskan kompleksitas, kualitas pengujian, dan bukti proses kolaborasi di GitHub. Kode yang berjalan tanpa jejak proses atau tanpa pemahaman individual tidak memenuhi tujuan tugas.")

    add_heading(doc, "1.1 Tujuan Pembelajaran", 2)
    add_bullets(doc, [
        "Memodelkan satu putusan sebagai objek Java dengan atribut yang dapat ditelusuri ke halaman sumber.",
        "Mengimplementasikan array dinamis, linked list, stack, atau queue dengan invariant yang jelas.",
        "Menerapkan operasi tambah, hapus, telusur, cari, filter, dan pelaporan tanpa koleksi utama bawaan Java.",
        "Menganalisis biaya operasi menggunakan jumlah perbandingan, perpindahan elemen, atau kunjungan node.",
        "Menguji kondisi normal, batas, dan gagal serta memperbaiki kesalahan melalui issue dan pull request.",
        "Membuktikan kontribusi dan pemahaman setiap anggota melalui riwayat Git, review kode, demo acak, dan perubahan langsung.",
    ])

    add_heading(doc, "1.2 Bentuk Kelompok dan Nilai Individu", 2)
    add_body(doc, "Kelompok terdiri dari 3 sampai 4 mahasiswa. Setiap kelompok menghasilkan satu repository, tetapi nilai setiap mahasiswa dapat berbeda. Nilai individual berasal dari kontribusi yang dapat ditelusuri, kualitas review terhadap pekerjaan anggota lain, pembelaan kode, dan kemampuan menyelesaikan perubahan kecil pada saat demo.")
    add_body(doc, "Penting. Pembagian pekerjaan tidak membatasi pertanyaan saat demo. Setiap anggota wajib memahami model data, struktur utama, operasi inti, pengujian, dan alasan pemilihan desain.", bold_lead="Penting.")

    add_heading(doc, "2 Dataset Putusan Pengadilan Narkotika", 1)
    add_heading(doc, "2.1 Sumber dan Pembagian Data", 2)
    add_body(doc, "Dosen menyediakan kumpulan PDF putusan pengadilan. Setiap kelompok menerima 50 putusan yang berbeda atau kombinasi yang ditentukan dosen. Berkas PDF sumber tidak diunggah ulang ke repository publik. Repository hanya menyimpan data terstruktur, identitas sumber, nomor halaman, dan checksum bila diperlukan.")
    add_bullets(doc, [
        "Setiap anggota bertanggung jawab mengekstrak jumlah putusan yang seimbang.",
        "Sedikitnya 20 persen record milik setiap anggota diperiksa silang oleh anggota lain.",
        "Setiap nilai yang tidak ditemukan ditulis sebagai nilai kosong yang sah disertai catatan, bukan diperkirakan.",
        "Nama terdakwa disamarkan menjadi kode pada dataset repository publik. Nomor perkara dan metadata putusan tetap digunakan sebagai identitas sumber.",
    ])
    add_body(doc, "Putusan contoh memperlihatkan bahwa identitas perkara, uraian barang bukti, pasal, tuntutan, pertimbangan, dan amar berada pada halaman yang berbeda. Karena itu, satu nomor halaman untuk seluruh record tidak cukup.")

    add_heading(doc, "2.2 Skema Minimum Satu Putusan", 2)
    fields = [
        ("caseId", "String", "Kode unik internal kelompok"),
        ("nomorPerkara", "String", "Nomor perkara pada putusan"),
        ("pengadilan", "String", "Nama Pengadilan Negeri"),
        ("tanggalPutusan", "LocalDate", "Tanggal putusan diucapkan"),
        ("terdakwaKode", "String", "Kode anonim, bukan nama lengkap"),
        ("jenisNarkotika", "String", "Jenis zat atau daftar jenis zat"),
        ("beratBarangBuktiGram", "double", "Berat netto; tulis aturan agregasinya"),
        ("pasalDakwaan", "String", "Pasal pada dakwaan yang relevan"),
        ("pasalTerbukti", "String", "Pasal yang dinyatakan terbukti"),
        ("tuntutanBulan", "int", "Tuntutan pidana penjara dalam bulan"),
        ("vonisBulan", "int", "Pidana penjara dalam bulan"),
        ("dendaRupiah", "long", "Pidana denda"),
        ("barangBukti", "String", "Ringkasan barang bukti utama"),
        ("keadaanMemberatkan", "String", "Ringkasan dari pertimbangan"),
        ("keadaanMeringankan", "String", "Ringkasan dari pertimbangan"),
        ("sourcePages", "String", "Halaman sumber per kelompok atribut"),
    ]
    add_table(doc, ["Atribut", "Tipe", "Makna"], fields, widths=[4.5, 3.2, 8.3], font_size=8.7)

    add_heading(doc, "2.3 Berkas Provenance", 2)
    add_body(doc, "Kelompok wajib membuat docs/data-provenance.csv. Satu baris mewakili satu atribut penting pada satu putusan, bukan hanya satu baris per PDF.")
    add_code_block(doc, [
        "case_id,field_name,value,source_file,source_page,extractor,reviewer,status",
        "P001,vonisBulan,60,putusan_001.pdf,20,Ayu,Bima,verified",
        "P001,beratBarangBuktiGram,49.39,putusan_001.pdf,3,Citra,Ayu,verified",
    ])

    add_heading(doc, "3 Pilihan Struktur Data", 1)
    add_body(doc, "Kelompok memilih satu struktur utama. Seluruh 50 objek Putusan harus berada di dalam struktur tersebut selama operasi aplikasi. Selain itu, kelompok membuat satu struktur sekunder sederhana untuk kebutuhan riwayat, antrean validasi, atau pembalikan proses.")
    structures = [
        ("Array dinamis", "Arsip utama dengan indeks", "resize, add, insert, get, set, remove, search", "Kapasitas minimal size dan elemen aktif tersusun sesuai desain"),
        ("Singly linked list", "Daftar putusan berantai", "addFirst, addLast, insert, get, remove, search", "head dan tail konsisten; node terakhir menunjuk null"),
        ("Stack", "Tumpukan penelaahan putusan", "push, pop, peek, searchPreserve, restore", "LIFO dan urutan kembali sama setelah pencarian non-destruktif"),
        ("Queue", "Antrean pemeriksaan putusan", "enqueue, dequeue, peek, rotateSearch, restore", "FIFO dan urutan kembali sama setelah filter atau pencarian"),
    ]
    add_table(doc, ["Pilihan", "Representasi", "Operasi minimum", "Invariant utama"], structures, widths=[3.0, 4.0, 4.7, 4.3], font_size=8.4)

    add_heading(doc, "3.1 Batasan Implementasi", 2)
    add_bullets(doc, [
        "Struktur utama dan sekunder harus generic dengan parameter tipe T.",
        "Penyimpanan inti tidak boleh memakai ArrayList, LinkedList, Stack, Vector, Queue, Deque, PriorityQueue, atau koleksi lain dari java.util.",
        "Array mentah Object[] atau T[] boleh dipakai untuk implementasi array dan stack.",
        "Iterator, stream, atau konversi ke koleksi bawaan tidak boleh dipakai untuk menyamarkan operasi inti.",
        "java.util hanya boleh dipakai untuk I/O, tanggal, pengujian, dan utilitas yang tidak menggantikan struktur utama.",
        "Setiap class struktur data memiliki method validateInvariant() atau pemeriksaan ekuivalen yang digunakan dalam test.",
    ])

    add_heading(doc, "3.2 Kontrak OOP Minimum", 2)
    add_code_block(doc, [
        "public interface StrukturData<T> {",
        "    void add(T value);",
        "    T get(int position);",
        "    T remove(int position);",
        "    int size();",
        "    boolean isEmpty();",
        "    boolean contains(T value);",
        "    void clear();",
        "}",
    ])
    add_body(doc, "Nama dan bentuk method boleh disesuaikan untuk stack atau queue, tetapi laporan desain harus menjelaskan pemetaan operasi terhadap kontrak umum dan alasan setiap penyimpangan.")

    add_heading(doc, "4 Fitur Aplikasi Wajib", 1)
    features = [
        ("Impor", "Membaca tepat 50 record CSV dan menolak record tidak valid tanpa menghentikan program."),
        ("Tampil", "Menampilkan ringkasan semua putusan dalam urutan struktur utama."),
        ("Tambah dan hapus", "Menjalankan operasi asli struktur; bukan membangun ulang dengan koleksi bawaan."),
        ("Cari", "Mencari nomor perkara atau caseId dan melaporkan jumlah langkah."),
        ("Filter", "Jenis narkotika, rentang berat barang bukti, pasal terbukti, dan rentang vonis."),
        ("Agregasi", "Jumlah perkara, rata-rata vonis, total denda, dan distribusi jenis narkotika."),
        ("Urutan", "Mengurutkan atau menghasilkan tampilan terurut berdasarkan vonis tanpa merusak invariant."),
        ("Audit", "Merekam operasi pengguna ke struktur sekunder dan dapat menampilkan riwayatnya."),
        ("Ekspor", "Menyimpan hasil pencarian atau laporan ke file teks atau CSV."),
    ]
    add_table(doc, ["Fitur", "Kriteria minimum"], features, widths=[3.6, 12.4], font_size=9)

    add_heading(doc, "4.1 Skenario yang Harus Dapat Didemonstrasikan", 2)
    add_numbered(doc, [
        "Muat 50 record dan buktikan size bernilai 50.",
        "Cari satu perkara yang ada, satu yang tidak ada, dan satu record pada posisi batas.",
        "Hapus elemen pertama, tengah, dan terakhir lalu tunjukkan perubahan pointer atau pergeseran elemen.",
        "Tambahkan kembali tiga record dan buktikan invariant serta urutan data.",
        "Jalankan filter gabungan dan cocokkan hasilnya dengan pemeriksaan manual dari provenance.",
        "Tunjukkan bahwa pencarian pada stack atau queue tidak mengubah urutan akhir.",
        "Masukkan record tidak valid dan tunjukkan pesan kesalahan serta keadaan struktur yang tetap konsisten.",
    ])

    add_heading(doc, "5 Analisis Algoritma dan Eksperimen", 1)
    add_body(doc, "Kelompok tidak cukup menyalin notasi Big O. Setiap operasi inti harus memiliki penjelasan berdasarkan implementasi sendiri, termasuk kasus terbaik, rata-rata yang diasumsikan, kasus terburuk, dan bukti dari pencacah operasi.")
    add_bullets(doc, [
        "Gunakan dataset berukuran 10, 25, dan 50 dari kumpulan yang sama.",
        "Catat jumlah perbandingan, pergeseran elemen, kunjungan node, push atau pop, serta enqueue atau dequeue sesuai struktur.",
        "Ulangi pencarian untuk posisi awal, tengah, akhir, dan data yang tidak ditemukan.",
        "Bandingkan hasil aktual dengan prediksi Big O dan jelaskan penyimpangan.",
        "Sertakan satu tabel trace manual untuk operasi yang dipilih dosen setelah tenggat kode.",
    ])
    add_table(doc, ["Operasi", "n", "Posisi kasus", "Prediksi", "Hitungan aktual", "Penjelasan"], [
        ("search", "10", "awal", "O(1) atau O(n)", "diisi kelompok", "diisi kelompok"),
        ("search", "25", "tengah", "diisi kelompok", "diisi kelompok", "diisi kelompok"),
        ("remove", "50", "akhir", "diisi kelompok", "diisi kelompok", "diisi kelompok"),
    ], widths=[2.5, 1.4, 2.8, 3.0, 3.0, 3.3], font_size=8.4)

    add_heading(doc, "6 Pengujian", 1)
    add_bullets(doc, [
        "Sedikitnya 20 test otomatis dengan JUnit atau test runner sederhana yang dapat dijalankan melalui satu perintah.",
        "Test mencakup struktur kosong, satu elemen, penuh atau resize, indeks negatif, indeks di luar batas, nilai null sesuai kebijakan, data duplikat, dan operasi berulang.",
        "Setiap bug yang ditemukan setelah integrasi dibuatkan GitHub Issue dengan langkah reproduksi dan test regresi.",
        "Repository harus memiliki perintah build dan test yang terdokumentasi serta dapat dijalankan pada komputer lain.",
    ])
    add_body(doc, "Dosen dapat mengganti urutan 50 record, menambahkan record duplikat, atau memakai dataset uji tersembunyi dengan skema yang sama. Hard coding keluaran tidak mendapat nilai fitur.")

    add_heading(doc, "7 GitHub dan Bukti Kolaborasi", 1)
    add_heading(doc, "7.1 Struktur Repository", 2)
    add_code_block(doc, [
        "uts-struktur-data-narkotika-kelompok-XX/",
        "|-- src/main/java/",
        "|-- src/test/java/",
        "|-- data/putusan-50.csv",
        "|-- docs/data-provenance.csv",
        "|-- docs/adr/",
        "|-- docs/trace/",
        "|-- docs/demo/",
        "|-- AI_USAGE.md",
        "|-- CONTRIBUTIONS.md",
        "|-- README.md",
        "`-- pom.xml atau build.gradle",
    ])

    add_heading(doc, "7.2 Workflow Wajib", 2)
    add_bullets(doc, [
        "Branch main hanya menerima perubahan melalui Pull Request.",
        "Setiap fitur dimulai dari GitHub Issue yang memiliki kriteria selesai dan penanggung jawab.",
        "Setiap anggota membuat sedikitnya 3 Pull Request bermakna dan mereview sedikitnya 2 Pull Request anggota lain.",
        "Satu Pull Request tidak boleh mencampur ekstraksi data, implementasi besar, dan dokumentasi yang tidak terkait.",
        "Review wajib memuat pertanyaan, temuan, atau saran teknis yang spesifik. Approval tanpa komentar tidak dihitung sebagai bukti review.",
        "Commit harus kecil, dapat dibangun, memiliki pesan deskriptif, dan tidak dibuat ulang untuk memalsukan kronologi pekerjaan.",
        "Tag final bernama uts-v1.0 dibuat dari commit yang didemonstrasikan. Perubahan setelah tenggat tidak dinilai kecuali diminta dosen.",
    ])

    add_heading(doc, "7.3 Bukti Kontribusi Individu", 2)
    evidence = [
        ("Ekstraksi data", "Baris provenance dengan nama extractor dan reviewer"),
        ("Implementasi", "Commit dan PR yang mengubah logika, bukan hanya format"),
        ("Pengujian", "Test yang ditulis dan bug yang ditemukan"),
        ("Review", "Komentar review yang merujuk baris atau perilaku tertentu"),
        ("Keputusan desain", "ADR yang ditulis atau ikut disetujui"),
        ("Pemahaman", "Jawaban demo dan perubahan langsung"),
    ]
    add_table(doc, ["Area", "Bukti yang diperiksa"], evidence, widths=[4.2, 11.8], font_size=9)
    add_body(doc, "Jumlah commit bukan nilai otomatis. Commit besar yang tidak dapat dijelaskan, commit trivial berulang, atau commit yang dibuat oleh satu anggota atas nama anggota lain dapat menurunkan nilai individual.")

    add_heading(doc, "8 Kebijakan Penggunaan AI", 1)
    add_body(doc, "AI generatif boleh digunakan sebagai alat bantu terbatas, tetapi seluruh penggunaan wajib dapat diaudit. Kelompok tetap bertanggung jawab atas kebenaran data, kode, pengujian, dan atribusi.")
    ai_rows = [
        ("Diizinkan dengan pencatatan", "Mendiskusikan konsep, meminta contoh kecil, menjelaskan error, meninjau test, atau memperbaiki kalimat dokumentasi."),
        ("Wajib diverifikasi", "Setiap saran AI harus diuji, disesuaikan dengan desain kelompok, dan dijelaskan oleh anggota yang menggunakannya."),
        ("Dilarang", "Menghasilkan seluruh repository atau laporan lalu mengaku sebagai pekerjaan sendiri; memasukkan data hukum yang tidak diverifikasi; menyembunyikan penggunaan AI; membuat commit palsu; atau memakai AI saat pembelaan individual kecuali dosen mengizinkan."),
    ]
    add_table(doc, ["Status", "Ketentuan"], ai_rows, widths=[4.0, 12.0], font_size=9)
    add_body(doc, "AI_USAGE.md memuat tanggal, anggota, alat, tujuan, prompt atau ringkasannya, bagian keluaran yang dipakai, perubahan yang dilakukan, dan cara verifikasi. Jika tidak menggunakan AI, file tetap ada dan menyatakan hal tersebut.")
    add_body(doc, "Tugas ini tidak dinilai dari kemampuan menghindari detektor AI. Keaslian dinilai dari konsistensi artefak proses, penguasaan kode, ketepatan sumber data, dan kemampuan memperbaiki program secara langsung.")

    add_heading(doc, "9 Artefak Autentikasi Pekerjaan", 1)
    add_numbered(doc, [
        "Checkpoint desain. Kelompok menjelaskan pilihan struktur dan invariant sebelum implementasi penuh.",
        "Checkpoint data. Dosen memilih tiga putusan dan meminta mahasiswa menunjukkan halaman sumber untuk atribut tertentu.",
        "Trace tertutup. Setelah kode dibekukan, dosen memberikan urutan operasi berbeda untuk ditelusuri manual.",
        "Dataset tersembunyi. Aplikasi dijalankan dengan record baru atau urutan berbeda.",
        "Pertanyaan acak. Setiap anggota menjelaskan bagian kode yang tidak selalu sesuai pembagian perannya.",
        "Perubahan langsung. Setiap anggota menerima satu perubahan kecil, misalnya mengubah aturan filter, menambah validasi, atau memperbaiki test gagal.",
        "Audit Git. Dosen memeriksa issue, branch, commit, PR, review, tag, dan keterkaitannya dengan CONTRIBUTIONS.md.",
    ])

    add_heading(doc, "10 Pembagian Kerja yang Disarankan", 1)
    roles = [
        ("Kurator data", "Mengatur pembagian PDF dan skema", "Tetap menulis test atau operasi struktur"),
        ("Engineer struktur", "Mengimplementasikan struktur dan invariant", "Tetap mengekstrak dan mereview data"),
        ("Engineer algoritma", "Pencarian, filter, statistik, pencacah", "Tetap mereview implementasi struktur"),
        ("Engineer kualitas", "Build, test, dataset tersembunyi, dokumentasi", "Tetap menulis fitur produksi"),
    ]
    add_table(doc, ["Peran", "Fokus", "Kewajiban silang"], roles, widths=[3.5, 6.3, 6.2], font_size=8.8)
    add_body(doc, "Peran boleh diputar. Tidak boleh ada anggota yang hanya mengerjakan slide, laporan, atau input data tanpa kontribusi teknis pada kode dan pengujian.")

    add_heading(doc, "11 Timeline Pengerjaan", 1)
    timeline = [
        ("Fase 1", "Hari 1 sampai 3", "Bentuk kelompok, terima 50 PDF, buat repo, issue, skema, dan ADR pilihan struktur", "Repo dan desain disetujui"),
        ("Fase 2", "Hari 4 sampai 8", "Ekstraksi data, provenance, implementasi dasar, test boundary", "50 record dan struktur lulus test dasar"),
        ("Fase 3", "Hari 9 sampai 13", "Fitur aplikasi, pencacah operasi, review silang, test regresi", "Aplikasi lengkap dan PR direview"),
        ("Fase 4", "Hari 14 sampai 17", "Eksperimen, dokumentasi, audit AI, perbaikan build", "Release candidate"),
        ("Bekukan kode", "Hari 18", "Merge PR final dan buat tag uts-v1.0", "Commit final tercatat"),
        ("Demo", "Sesuai jadwal", "Demo, audit sumber, pertanyaan acak, perubahan langsung", "Nilai kelompok dan individu"),
    ]
    add_table(doc, ["Fase", "Waktu", "Aktivitas", "Hasil"], timeline, widths=[2.4, 3.2, 7.0, 3.4], font_size=8.5)

    add_heading(doc, "12 Rubrik Penilaian", 1)
    rubric = [
        ("Dataset dan provenance", "10", "50 record valid, sumber per atribut, pemeriksaan silang, anonimisasi"),
        ("Implementasi struktur utama", "25", "Generic, operasi benar, boundary aman, invariant terjaga, tanpa koleksi terlarang"),
        ("Fitur dan algoritma", "15", "Cari, filter, agregasi, urutan, audit, ekspor bekerja pada struktur pilihan"),
        ("Test dan analisis", "10", "Test otomatis, regresi, pencacah operasi, Big O, trace manual"),
        ("Git dan kolaborasi", "15", "Issue, PR, review, commit, tag, dan kontribusi individual dapat diaudit"),
        ("Dokumentasi dan transparansi AI", "10", "README, ADR, provenance, kontribusi, dan AI_USAGE lengkap serta konsisten"),
        ("Demo dan pembelaan individual", "15", "Penjelasan, audit sumber, pertanyaan acak, dan perubahan langsung"),
        ("TOTAL", "100", ""),
    ]
    add_table(doc, ["Komponen", "Bobot", "Indikator"], rubric, widths=[5.0, 2.2, 8.8], font_size=8.8)

    add_heading(doc, "12.1 Batas Nilai dan Pelanggaran", 2)
    add_bullets(doc, [
        "Program tidak dapat dikompilasi atau dijalankan saat pemeriksaan: nilai keseluruhan maksimal 50 sebelum perbaikan yang diizinkan.",
        "Koleksi bawaan menggantikan struktur utama: komponen implementasi struktur bernilai nol dan nilai keseluruhan maksimal 60.",
        "Kurang dari 50 putusan valid atau provenance tidak dapat diperiksa: pengurangan pada dataset, fitur, dan demo sesuai dampaknya.",
        "Anggota tidak dapat menjelaskan kontribusi yang tercatat atas namanya: nilai individual pada Git dan pembelaan dapat bernilai nol.",
        "Plagiarisme, pemalsuan commit, data sumber, atau laporan penggunaan AI diproses sesuai aturan akademik program studi.",
    ])

    add_heading(doc, "13 Format Pengumpulan", 1)
    add_bullets(doc, [
        "URL repository GitHub yang dapat diakses dosen.",
        "Release atau tag final uts-v1.0 sebelum tenggat.",
        "README berisi identitas kelompok, struktur pilihan, cara build, cara test, cara menjalankan, dan contoh perintah.",
        "data/putusan-50.csv dan docs/data-provenance.csv tanpa PDF sumber.",
        "docs/adr berisi sedikitnya dua keputusan: pemilihan struktur dan strategi pencarian atau pengurutan.",
        "CONTRIBUTIONS.md dengan tautan ke issue, PR, review, dan commit utama setiap anggota.",
        "AI_USAGE.md sesuai kebijakan pada Bagian 8.",
    ])
    add_body(doc, "Tidak ada pengumpulan ZIP sebagai sumber utama. Dosen menilai isi repository pada tag final. Salinan ZIP hanya diminta jika platform GitHub tidak dapat diakses.")

    add_heading(doc, "14 Sesi Demo dan Pembelaan", 1)
    demo_rows = [
        ("5 menit", "Persiapan dan checkout tag final"),
        ("10 menit", "Demo skenario wajib dan invariant"),
        ("5 menit", "Audit tiga atribut putusan ke halaman sumber"),
        ("8 sampai 12 menit", "Pertanyaan acak per anggota"),
        ("5 sampai 10 menit", "Perubahan langsung atau perbaikan test"),
    ]
    add_table(doc, ["Durasi", "Kegiatan"], demo_rows, widths=[4.0, 12.0], font_size=9)
    add_body(doc, "Dosen dapat mengubah urutan kegiatan sesuai jumlah kelompok. Ketidakhadiran mengikuti aturan ujian mata kuliah dan harus disertai bukti yang berlaku.")

    add_heading(doc, "15 Checklist Sebelum Membuat Tag Final", 1)
    add_bullets(doc, [
        "[ ] Repository dapat di-clone dan dibangun dari komputer bersih.",
        "[ ] Semua test lulus melalui satu perintah.",
        "[ ] Dataset berisi tepat 50 record yang valid.",
        "[ ] Provenance memuat halaman sumber dan reviewer.",
        "[ ] Struktur utama tidak memakai koleksi terlarang.",
        "[ ] validateInvariant lulus setelah setiap skenario kritis.",
        "[ ] Issue, PR, dan review memiliki tautan yang benar.",
        "[ ] CONTRIBUTIONS.md dan AI_USAGE.md sudah diperbarui.",
        "[ ] Tag uts-v1.0 menunjuk commit yang akan didemonstrasikan.",
        "[ ] Setiap anggota dapat menjelaskan dan mengubah bagian mana pun dari program.",
    ])

    add_heading(doc, "16 Penutup", 1)
    add_body(doc, "Tugas ini mengukur kemampuan menerjemahkan konsep struktur data menjadi program yang dapat diuji dan dipertanggungjawabkan. Kelompok harus menunjukkan hubungan antara data putusan, pilihan representasi, perilaku setiap operasi, biaya algoritma, dan bukti kolaborasi. Repository akhir menjadi rekaman teknis proses tersebut.")

    # Word should refresh page fields when opened.
    settings = doc.settings._element
    update_fields = settings.find(qn("w:updateFields"))
    if update_fields is None:
        update_fields = OxmlElement("w:updateFields")
        settings.append(update_fields)
    update_fields.set(qn("w:val"), "true")

    doc.core_properties.title = "Panduan Penugasan Pengganti Ujian Tengah Semester Struktur Data"
    doc.core_properties.subject = "Studi kasus 50 putusan pengadilan narkotika"
    doc.core_properties.keywords = "struktur data, Java, putusan narkotika, GitHub, UTS"
    doc.save(OUTPUT)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Bangun panduan UTS dari dokumen referensi PBO.")
    parser.add_argument("reference", type=Path, help="Path dokumen referensi PBO (.docx)")
    build(parser.parse_args().reference)
