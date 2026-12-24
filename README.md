# Putusan-Strudat-Java — Struktur Data Java (OOP)

Proyek ini mengimplementasikan struktur data dari nol agar cara kerjanya terlihat,
bukan sekadar memakai `ArrayList`, `LinkedList`, `Stack`, atau `Queue` bawaan Java.
Semua class memakai **generic type** (`T`), sehingga dapat menyimpan `String`,
`Integer`, atau object lain.

## Struktur dan method utama

| Struktur | Gambaran | Method utama | Prinsip / kompleksitas |
|---|---|---|---|
| `DynamicArray<T>` | Elemen berurutan; kapasitas menjadi 2x saat penuh | `add`, `get`, `set`, `remove`, `indexOf` | `get` O(1), sisip/hapus O(n) |
| `SinglyLinkedList<T>` | Tiap node menunjuk node berikutnya | `addFirst`, `addLast`, `get`, `removeFirst`, `removeLast`, `remove` | operasi di head O(1), pencarian O(n) |
| `ArrayStack<T>` | Stack di atas dynamic array | `push`, `pop`, `peek` | LIFO (*last in, first out*) |
| `LinkedQueue<T>` | Queue dengan pointer `front` dan `rear` | `enqueue`, `dequeue`, `peek` | FIFO (*first in, first out*) |
| `SimpleHashMap<K,V>` | Array bucket dengan separate chaining dan resize | `put`, `get`, `remove`, `containsKey` | O(1) rata-rata, O(n) terburuk |
| `BinaryTree<T>` | Maksimal dua anak, pengisian per level | `add`, `contains`, preorder, inorder, postorder, level-order | Pencarian O(n) |
| `BinarySearchTree<T>` | Anak kiri lebih kecil, anak kanan lebih besar | `add`, `find`, `remove`, `inOrder` | O(h), terburuk O(n) |
| `AVLTree<T>` | BST dengan keseimbangan tinggi dan rotasi | operasi BST, `rotationCount` | O(log n) untuk pencarian, tambah, hapus |
| `Graph<T>` | Adjacency list tak berarah dengan bobot edge | `addVertex`, `addEdge`, `removeEdge`, `bfs`, `dfs`, `kruskal` | Traversal O(V+E), Kruskal O(V + E log E) rata-rata |

## Cara menjalankan

Memerlukan JDK 17 atau versi yang lebih baru.

```bash
mkdir -p out
javac -d out $(find src/main/java -name '*.java')
java -cp out id.belajar.strukturdata.Main
```

Program `Main` memperlihatkan keadaan struktur sebelum dan sesudah setiap operasi.

## Studi kasus putusan narkotika

Program dapat membaca satu atau beberapa PDF putusan, mengekstrak atribut minimum
dalam panduan UTS, membentuk objek `PutusanNarkotika`, lalu menyimpannya pada
`ArrayStack<PutusanNarkotika>`. Stack dan dynamic array tetap dibuat dari nol.

Ekstraksi memakai Poppler `pdftotext`, karena JDK tidak menyediakan parser PDF.
Pastikan `pdftotext` tersedia pada `PATH`, atau isi `PDFTOTEXT_COMMAND` dengan path
executable. PDF hasil pindai perlu di-OCR terlebih dahulu.

Lima data dummy fiktif:

```bash
mkdir -p out
javac -d out $(find src/main/java -name '*.java')
java -cp out id.belajar.strukturdata.Main --dummy
```

Nilai yang sama juga disediakan sebagai contoh tabular di `data/dummy-putusan.csv`.

Ekstraksi satu atau beberapa PDF:

```bash
PDFTOTEXT_COMMAND=/path/ke/pdftotext \
java -cp out id.belajar.strukturdata.Main /path/putusan-1.pdf /path/putusan-2.pdf
```

Self-test tanpa JUnit:

```bash
javac -d out $(find src/main/java src/test/java -name '*.java')
java -ea -cp out id.belajar.putusan.PutusanStackSelfTest
java -ea -cp out id.belajar.putusan.PutusanStructuresSelfTest
```

Semua hasil ekstraksi PDF diberi `perluVerifikasi=true`. Regex hanya menghasilkan
calon nilai; mahasiswa wajib membandingkan nomor perkara, amar, pasal, berat barang
bukti, dan halaman sumber dengan PDF asli sebelum memakai dataset final.

## Inti cara kerja

### Dynamic array

`size` adalah jumlah data yang benar-benar tersimpan, sedangkan `capacity` adalah
panjang array internal. Saat `size + 1` melebihi kapasitas, array baru berukuran dua
kali lebih besar dibuat dan seluruh data disalin ke sana.

### Linked list

Setiap `Node` memiliki `data` dan `next`. `head` menunjuk node pertama dan `tail`
menunjuk node terakhir. Menghapus node pertama cukup memindahkan `head` ke
`head.next`.

### Stack

`push` menaruh data di bagian atas. `pop` mengambil sekaligus menghapus data paling
atas, sedangkan `peek` hanya melihatnya. Contoh alami: tombol Back atau fitur Undo.

### Queue

`enqueue` memasukkan data lewat `rear`, sedangkan `dequeue` mengeluarkannya lewat
`front`. Contoh alami: antrean pelanggan atau antrean pekerjaan printer.

Dalam studi kasus, putusan yang pertama diterima diperiksa lebih dahulu. D001
keluar saat `dequeue`, kemudian D002 berada di posisi `front`.

### HashMap

Nomor perkara menjadi key dan objek putusan menjadi value. Hash menentukan bucket;
collision diselesaikan dengan rantai node. Saat load factor lebih dari 0,75,
kapasitas ditingkatkan dan key ditempatkan kembali sesuai hash. Demo menampilkan
bucket, pencarian, penghapusan, dan pemulihan data.

### Binary Tree, BST, dan AVL Tree

Binary Tree mengisi node dari kiri ke kanan per level. BST mengurutkan putusan
menurut vonis dalam bulan, lalu `caseId` sebagai pembeda ketika vonisnya sama.
AVL memakai aturan BST yang sama dan menjalankan rotasi LL, RR, LR, atau RL
untuk menjaga selisih tinggi subtree maksimum satu. Demo mencetak cabang L/R,
traversal, tinggi kedua tree, jumlah rotasi, dan invariant setelah penghapusan.

### Graph, BFS, dan DFS

Tiap vertex merupakan `caseId`. Edge tak berarah dibentuk ketika dua objek
memiliki setidaknya satu jenis narkotika yang sama. Edge hanya menggambarkan
kesamaan atribut dataset fiktif atau hasil ekstraksi, tanpa menyimpulkan hubungan hukum.

```text
D003 (Ekstasi) -- D005 (Sabu + Ekstasi)
                   /             \
              D001 (Sabu) -- D004 (Sabu)

D002 (Ganja)   [vertex terisolasi]
```

Dari D005, BFS memakai queue untuk mengunjungi putusan berdasarkan jarak edge.
DFS memakai stack untuk menyusuri cabang sejauh mungkin sebelum berpindah cabang.
Kedua traversal mencatat vertex yang telah dikunjungi untuk menangani siklus.

| Metode | Urutan kunjungan pada demo |
|---|---|
| BFS | D005 → D001 → D003 → D004 |
| DFS | D005 → D001 → D004 → D003 |

D002 berada di komponen terpisah dan dapat ditelusuri dengan titik awal D002.
Program menampilkan isi queue atau stack pada setiap langkah traversal. Untuk
PDF, graph dibentuk dari atribut yang berhasil diekstrak. Semua struktur tambahan
menerima record yang sama melalui `PutusanStructureDemo`.

### Minimum Spanning Tree dengan Kruskal

Bobot setiap edge adalah selisih absolut vonis kedua putusan dalam bulan.
Kruskal mengurutkan edge dari bobot terkecil ke terbesar. Union-find menentukan
apakah kedua ujung edge sudah berada dalam komponen yang sama. Jika sama, edge
dilewati karena akan membentuk siklus. Untuk bobot yang sama, demo memakai
urutan penyisipan edge.

Pada lima putusan dummy, Kruskal memilih D003–D005 (0 bulan),
D001–D004 (24 bulan), dan D001–D005 (24 bulan). Edge D004–D005 (48 bulan)
dilewati karena akan membentuk siklus. Hasilnya adalah **minimum spanning
forest** dengan total bobot **48 bulan**, satu pohon berisi empat putusan, dan
D002 sebagai vertex terisolasi. Program mencetak trace, edge terpilih, dan
daftar komponen. Pada graph terhubung, hasilnya berupa satu MST.
