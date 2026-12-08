# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 10: EXCEPTION HANDLING DAN VALIDASI STATE OBJEK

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
1. Memahami perbedaan Error, Checked Exception, dan Unchecked Exception.
2. Membuat Custom Exception class yang mencerminkan pelanggaran aturan bisnis logistik.
3. Memasang defensive assertion dan exception throwing pada constructor dan setter.
4. Menerapkan blok try-catch untuk menjaga aplikasi tidak crash saat terjadi kesalahan input.

---

## 2. DASAR TEORI & PRINSIP OOP
Exception Handling adalah mekanisme penanganan kondisi abnormal atau kegagalan yang terjadi saat runtime secara terstruktur.

Dengan membuat Custom Exception (turunan dari Exception atau RuntimeException), program dapat memberikan informasi kesalahan yang spesifik terhadap domain bisnis, menghentikan eksekusi operasi ilegal, serta menjamin objek tidak berada dalam state yang korup.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Proyek Nusantara Cargo mengimplementasikan 4 Custom Exception:
1. InvalidShipmentException: Dilempar ketika nilai dimensi $\le 0$, tarif $\le 0$, atau field resi/kota/pengirim kosong.
2. SpoilageRiskException: Dilempar oleh konstruktor ColdChainShipment ketika durasi transit > 24 jam atau suhu target di luar batas aman.
3. RouteMismatchException: Dilempar oleh DeliveryManifest.addShipment() ketika kota tujuan paket tidak cocok dengan wilayah rute kurir (misal paket Gresik dimuat ke truk Surabaya).
4. OvercapacityException: Dilempar ketika akumulasi berat paket di truk melampaui kapasitas maksimum armada.

### Cuplikan Kode Sumber Relevan

#### Pencegahan Pembusukan dengan SpoilageRiskException
```java
if (transitHours > 24) {
    throw new SpoilageRiskException(
        "Risiko Pembusukan! Durasi transit " + transitHours + " jam melebihi toleransi rantai dingin (maks 24 jam).",
        transitHours, targetTempCelsius
    );
}
```

### Bukti Visual & Tangkapan Layar

![Alert Dialog SpoilageRiskException pada JavaFX](../docs/screenshots/02_error_coldchain.png)

*Alert Dialog SpoilageRiskException pada JavaFX*

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Apa perbedaan 'throw' dan 'throws'?
**Jawaban:**
'throw' adalah kata kunci untuk secara aktif melempar satu objek instan exception (misal: throw new SpoilageRiskException(...)); sedangkan 'throws' dicantumkan pada deklarasi method untuk memberi tahu pemanggil bahwa method tersebut berpotensi memicu exception.

### Mengapa pemeriksaan kapasitas truk dilakukan sebelum penambahan paket?
**Jawaban:**
Untuk memastikan prinsip transaksional dan keamanan operasional. Jika berat paket ditambahkan terlebih dahulu sebelum dicek, state kapasitas truk akan sempat berada dalam kondisi kelebihan beban ilegal (overload) di memori.

### Apa akibatnya jika exception ditangkap (catch) tetapi dibiarkan kosong tanpa penanganan?
**Jawaban:**
Ini disebut fenomena 'swallowing exception'. Program akan terus berjalan dalam keadaan data yang cacat atau salah tanpa ada peringatan kepada pengguna, menyulitkan pelacakan bug dan berpotensi merusak konsistensi data database.

### Mengapa perubahan state tidak boleh ditempatkan di dalam blok finally?
**Jawaban:**
Blok 'finally' selalu dieksekusi baik operasi berhasil maupun gagal. Jika pembaruan state diletakkan di finally, data akan tetap diperbarui meskipun terjadi error pada blok try, merusak konsistensi.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 10 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
