# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 15: DEMONSTRASI PROYEK DAN EVALUASI PEMAHAMAN INDIVIDU

**Identitas Mahasiswa:**
- **Nama Mahasiswa:** Ahmad Yasar Maulana Dais
- **NRP:** 3125522018
- **Kelas:** 2 D3 Teknik Informatika A
- **Program Studi:** D3 Teknik Informatika
- **Departemen:** Teknik Informatika dan Komputer
- **Institusi:** Politeknik Elektronika Negeri Surabaya (PENS) PSDKU Sumenep
- **Dosen Pengampu:** Nirwana Haidar Hari, S.Pd., M.Kom.
- **Tahun Akademik:** 2026
- **Judul Proyek Studi Kasus:** Nusantara Cargo & Cold-Chain Logistics (Desktop JavaFX)

---

## 1. TUJUAN PRAKTIKUM
1. Menyajikan demonstrasi sistem perangkat lunak operasional Nusantara Cargo & Cold-Chain Logistics secara utuh.
2. Mempertanggungjawabkan pemahaman komprehensif terhadap 9 pilar Object-Oriented Programming (OOP) yang diterapkan.
3. Membuktikan integrasi rancangan konseptual (Use Case, ERD, Activity, Class Diagram) terhadap eksekusi aplikasi riil.
4. Mengevaluasi keandalan arsitektur perangkat lunak terhadap skenario penanganan anomali data di lapangan.
5. Menyusun refleksi akhir serta rencana penyempurnaan sistem logistik untuk skalabilitas masa depan.

---

## 2. DASAR TEORI & PRINSIP OOP
Demonstrasi Proyek Akhir dan Evaluasi Pemahaman Individu adalah tahap puncak dalam metode pembelajaran berbasis proyek (Project-Based Learning). Tujuan tahap ini bukan sekadar memperlihatkan bahwa aplikasi dapat berjalan, melainkan menguji kedalaman pemahaman rekayasa perangkat lunak dari mahasiswa.

Aspek yang dinilai mencakup:
1. Kesesuaian Desain Arsitektur: Bagaimana konsep Encapsulation, Inheritance, Polymorphism, Abstraction, Composition, Aggregation, Exception, I/O Stream, dan GUI saling terhubung harmonis.
2. Integritas Data & Transaksional: Kemampuan sistem menjaga konsistensi state objek meskipun menghadapi input salah, kegagalan rute, atau interupsi sistem.
3. Kualitas Kode (Code Cleanliness): Kerapian penamaan variabel, modularitas paket, penghindaran antipattern, serta kemudahan pengembangan fitur baru (maintainability & extensibility).

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Ringkasan Eksekutif Proyek Nusantara Cargo:
- Identitas Proyek: Nusantara Cargo & Cold-Chain Logistics.
- Pengembang: Ahmad Yasar Maulana Dais (NRP: 3125522018), 2 D3 Teknik Informatika A, Politeknik Elektronika Negeri Surabaya (PENS) 2026.
- Solusi Fungsional yang Dibangun:
  1. Registrasi Kargo Polimorfik: Mendukung 3 kategori pengiriman khusus (Regular, Volume, Cold-Chain) dengan rumus tarif IATA dan biaya pendingin otomatis.
  2. Proteksi Mutlak Cold-Chain: Mencegah pembusukan obat/makanan via SpoilageRiskException jika transit > 24 jam.
  3. Zone-Based Manifest Routing: Pengelompokan pengiriman per wilayah tujuan (Surabaya vs Gresik) dengan proteksi RouteMismatchException.
  4. Kontrol Muatan Truk: Menolak muatan berlebih (overcapacity) demi keselamatan kurir.
  5. Audit Trail Transparan: Komposisi riwayat status pelacakan paket (TrackingLog).
  6. Rekapitulasi & Ekspor Laporan: Filter omzet harian/bulanan ke format berkas teks .txt.
  7. Persistensi CSV Andal: Penyimpanan transaksional shipments.csv dengan proteksi unsaved changes.
  8. Desktop GUI JavaFX Modern: Tampilan antarmuka responsif bertema dark-slate/emerald yang nyaman digunakan.

Kesiapan Berkas Demonstrasi:
- Kode Sumber Lengkap: src/com/nusantaracargo/
- Berkas Data Transaksi: data/shipments.csv
- Dokumen Laporan Komprehensif: LAPORAN_PROYEK.md, .docx, dan .pdf
- File Presentasi Resmi: PRESENTASI_PROYEK.pptx (10 slide lengkap dengan speaker notes dan gambar diagram asli)
- Diagram UML & Bukti Eksekusi: Tersimpan lengkap pada docs/diagrams/ dan docs/screenshots/.

### Cuplikan Kode Sumber Relevan

#### Ekspor Laporan Rekapitulasi Omzet ke Berkas Teks (ShipmentRepository.java)
```java
public void exportReportToTxt(String filePath, String reportContent) throws IOException {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
        writer.write("=====================================================");
        writer.newLine();
        writer.write("        NUSANTARA CARGO & COLD-CHAIN LOGISTICS       ");
        writer.newLine();
        writer.write("          LAPORAN RESMI AUDIT OPERASIONAL            ");
        writer.newLine();
        writer.write("=====================================================");
        writer.newLine();
        writer.write(reportContent);
        writer.newLine();
        writer.write("Dicetak secara otomatis oleh Sistem Nusantara Cargo.");
    }
}
```

### Bukti Visual & Tangkapan Layar

![Arsitektur Class Diagram Komprehensif Nusantara Cargo](../docs/diagrams/04_class_diagram.png)

*Arsitektur Class Diagram Komprehensif Nusantara Cargo*

![Alur Activity Diagram Registrasi dan Rute Manifest](../docs/diagrams/03_activity_diagram.png)

*Alur Activity Diagram Registrasi dan Rute Manifest*

![Dashboard Utama Antarmuka JavaFX](../docs/screenshots/01_dashboard_utama.png)

*Dashboard Utama Antarmuka JavaFX*

![Pelacakan Riwayat Status dan Manifest Sukses Dimuat](../docs/screenshots/05_manifest_sukses_dan_tracking.png)

*Pelacakan Riwayat Status dan Manifest Sukses Dimuat*

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Keputusan desain apa yang paling membantu menjaga konsistensi data dalam sistem Nusantara Cargo?
**Jawaban:**
Pemisahan tanggung jawab secara ketat melalui Encapsulation dan Custom Exception. Dengan menempatkan validasi di dalam constructor model (seperti pencegahan transit > 24 jam pada ColdChainShipment dan pencegahan salah rute pada DeliveryManifest), objek ilegal mustahil tercipta atau masuk ke dalam database repository. Hal ini menjamin konsistensi data terjaga di level arsitektur inti.

### Bagagian mana yang paling sulit diubah atau dikembangkan, dan apa penyebabnya?
**Jawaban:**
Bagian sinkronisasi pembacaan CSV (File I/O) dengan hierarki polimorfisme kargo. Karena berkas CSV merupakan teks datar (flat-file), sistem harus memecah token string dan merekonstruksi kembali objek konkret yang tepat (apakah Regular, Volume, atau Cold-Chain) serta memulihkan riwayat Komposisi List<TrackingLog> tanpa kehilangan satu pun relasi objek.

### Pengujian apa yang paling kuat membuktikan bahwa aplikasi bekerja sesuai kebutuhan bisnis nyata?
**Jawaban:**
Pengujian integrasi alur operasional armada: ketika kurir mencoba memasukkan paket beda wilayah (Gresik) ke dalam truk khusus Surabaya, sistem menolak seketika (RouteMismatchException); lalu saat paket yang sesuai dimasukkan tetapi melebihi beban truk, sistem kembali menolak (OvercapacityException). Saat paket yang benar dan muatan aman dimasukkan, sistem berhasil memperbarui progress bar dan mencatat log pelacakan. Ini membuktikan sistem melindungi bisnis dari kerugian nyata di lapangan.

### Jika di masa depan ditambahkan fitur baru seperti 'Pengiriman Maritim / Container Kapal Laut', class mana saja yang perlu diubah dan mengapa?
**Jawaban:**
Berkat arsitektur OOP yang menerapkan Open-Closed Principle (OCP), kita hanya perlu: 1) Membuat subclass baru 'MaritimeShipment extends Shipment' dengan atribut nomor kontainer dan pelabuhan bongkar; 2) Meng-override calculateTotalCost() sesuai tarif kontainer laut; 3) Menambahkan opsi pada UI JavaFX. Kelas-kelas lama seperti RegularShipment, ColdChainShipment, Courier, dan DeliveryManifest sama sekali tidak perlu diubah. Ini adalah bukti kekuatan arsitektur OOP yang modular.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 15 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
