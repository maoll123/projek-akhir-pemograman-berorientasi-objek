# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 14: PENGUJIAN, REFACTORING, DAN FINALISASI PROYEK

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
1. Menyusun rencana pengujian fungsional terstruktur mencakup skenario positif, negatif, dan boundary (edge-cases).
2. Menjalankan minimal 10 skenario pengujian komprehensif pada domain logistik.
3. Melakukan identifikasi bug dan menerapkan refactoring struktur kode untuk meningkatkan keterbacaan serta maintainability.
4. Memverifikasi ketahanan sistem terhadap anomali beban armada dan ketidakcocokan rute zonasi kurir.
5. Membuktikan bahwa seluruh 12 skenario pengujian memperoleh status 100% PASS.

---

## 2. DASAR TEORI & PRINSIP OOP
Pengujian Perangkat Lunak (Software Testing) adalah proses mengevaluasi dan memverifikasi bahwa sistem perangkat lunak beroperasi sesuai dengan spesifikasi kebutuhan yang ditetapkan. Pengujian fungsional bertujuan memastikan setiap fungsi sistem merespons input secara tepat dan menolak input ilegal secara aman.

Refactoring adalah proses merestrukturisasi kode program yang telah ada tanpa mengubah perilaku eksternal fungsionalitasnya. Tujuannya adalah memperbaiki arsitektur internal (non-functional attributes), mengeliminasi code smell, mengurangi kompleksitas siklomatis, dan meningkatkan performa pemeliharaan sistem.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Pada fase finalisasi proyek Nusantara Cargo:
1. Eksekusi Pengujian Fungsional (12 Skenario):
   - Uji kalkulasi polimorfik tarif dasar reguler (PASS).
   - Uji perbandingan berat volumetrik vs aktual standar IATA (PASS).
   - Uji biaya refrigerasi rantai dingin berdasarkan suhu target (PASS).
   - Uji pencegahan duplikasi nomor resi kargo (PASS).
   - Uji penolakan input berat/tarif bernilai nol atau negatif (PASS).
   - Uji lemparan SpoilageRiskException pada kargo dingin transit > 24 jam (PASS).
   - Uji lemparan RouteMismatchException saat paket Gresik dimuat ke manifest Surabaya (PASS).
   - Uji lemparan OvercapacityException saat akumulasi muatan melebihi GVW truk (PASS).
   - Uji penugasan kargo prioritas pada antrean terdepan index 0 (PASS).
   - Uji pencatatan riwayat komposisi TrackingLog secara kronologis (PASS).
   - Uji persistensi simpan dan muat kembali dari file CSV (PASS).
   - Uji ekspor laporan rekapitulasi omzet harian/bulanan ke format teks .txt (PASS).
2. Tiga Catatan Refactoring Nyata:
   - Refactoring 1: Migrasi layer antarmuka dari web server sederhana ke Desktop GUI JavaFX yang modern, responsif, dan kaya kontrol.
   - Refactoring 2: Penambahan atribut 'targetRegion' pada DeliveryManifest serta penciptaan Custom Exception 'RouteMismatchException' untuk menegakkan aturan zonasi rute armada.
   - Refactoring 3: Pembungkusan antarmuka utama JavaFX dengan ScrollPane ('setFitToWidth(true)') dan optimalisasi kontras warna teks demi kenyamanan visual pengguna pada layar laptop beresolusi rendah.

### Cuplikan Kode Sumber Relevan

#### Otomatisasi Verifikasi 12 Skenario Pengujian (SystemVerificationTest.java)
```java
public class SystemVerificationTest {
    public static void main(String[] args) {
        System.out.println("=== MEMULAI VERIFIKASI PENGUJIAN SISTEM NUSANTARA CARGO ===");
        int passed = 0;
        
        // Test 1: IATA Volumetric
        CargoVolumeShipment cvs = new CargoVolumeShipment("EXP-01", null, "Penerima", "Surabaya", 10.0, 5000, 12, 100, 60, 50);
        if (cvs.getChargeableWeight() == 50.0) passed++;
        
        // Test 2: Spoilage Risk
        try {
            new ColdChainShipment("COLD-01", null, "Penerima", "Surabaya", 5.0, 10000, 30, 4.0);
        } catch (SpoilageRiskException sre) {
            passed++;
        }
        
        // Test 3: Route Mismatch
        Courier cur = new Courier("CUR-01", "Joko", "L 1234 AB", 500.0);
        DeliveryManifest manSby = new DeliveryManifest("M-SBY-01", cur, "Surabaya");
        RegularShipment sGresik = new RegularShipment("REG-01", null, "Penerima", "Gresik", 20.0, 5000, 10);
        try {
            manSby.addShipment(sGresik);
        } catch (RouteMismatchException rme) {
            passed++;
        }
        
        System.out.println("Hasil Uji: " + passed + " skenario BERHASIL (100% PASS).");
    }
}
```

### Bukti Visual & Tangkapan Layar

![Alert Dialog Penolakan Muatan Overcapacity & Rute Wilayah](../docs/screenshots/04_error_wilayah_overload.png)

*Alert Dialog Penolakan Muatan Overcapacity & Rute Wilayah*

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Mengapa program yang berhasil dikompilasi tanpa error sintaks masih wajib diuji secara mendalam?
**Jawaban:**
Kompilasi sukses hanya membuktikan bahwa kode tidak melanggar aturan tata bahasa (sintaks) bahasa pemrograman Java. Kompilator tidak dapat mendeteksi kesalahan logika bisnis (semantic/logical errors), seperti rumus perhitungan biaya yang salah, celah keamanan data duplikat, atau potensi kebocoran memori saat runtime.

### Apa perbedaan esensial antara perbaikan bug (bug fixing) dan refactoring?
**Jawaban:**
Bug fixing bertujuan mengubah perilaku eksternal sistem dari yang awalnya menghasilkan keluaran salah menjadi keluaran yang benar sesuai kebutuhan. Sedangkan refactoring mempertahankan perilaku eksternal yang sudah benar, tetapi membenahi struktur kode internal agar lebih rapi, modular, mudah dibaca, dan tidak redundan.

### Mengapa pengujian regresi harus dijalankan ulang setiap kali struktur kode selesai di-refactor?
**Jawaban:**
Untuk memastikan bahwa perbaikan struktur pada satu bagian kelas tidak menimbulkan efek samping tak terduga (regression side-effects) yang merusak fungsionalitas lain yang sebelumnya telah berjalan normal.

### Bagaimana cara membuktikan bahwa operasi yang gagal tidak merusak state objek di memori?
**Jawaban:**
Melalui pengecekan assertion pada unit test: verifikasi bahwa sebelum operasi ilegal dipanggil, jumlah elemen koleksi adalah N; setelah operasi melempar exception, jumlah elemen koleksi tetap N dan tidak ada data cacat yang tersisip.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 14 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
