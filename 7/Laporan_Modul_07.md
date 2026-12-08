# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 7: ABSTRACT CLASS, ABSTRACT METHOD, DAN INTERFACE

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
1. Merancang Abstract Class sebagai kerangka kerja kelas induk yang tidak dapat diinstansiasi.
2. Mendefinisikan Abstract Method untuk memaksakan kontrak perilaku bagi seluruh turunan.
3. Merancang Interface sebagai kontrak fungsional lintas hierarki kelas.
4. Menerapkan multiple interface inheritance pada kelas domain logistik.

---

## 2. DASAR TEORI & PRINSIP OOP
Abstract Class adalah kelas yang memiliki setidaknya satu method abstrak dan tidak dapat diinstansiasi langsung menggunakan kata kunci 'new'. Fungsinya adalah mendefinisikan kerangka umum dan kode bersama bagi subclass.

Interface adalah cetak biru perilaku murni yang hanya mendeklarasikan method tanpa implementasi (sebelum Java 8). Interface memungkinkan standarisasi kontrak layanan bagi kelas-kelas yang tidak saling berhubungan darah pewarisan.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Proyek Nusantara Cargo mengimplementasikan:
1. Abstract Class Shipment: Menjadi induk abstrak yang mewajibkan method abstract double getChargeableWeight(), abstract double calculateTotalCost(), dan abstract String getShipmentType().
2. Interface Trackable: Mendefinisikan method void addTrackingUpdate(String loc, String desc) dan String getTrackingHistory().
3. Interface Persistable: Mendefinisikan method String toCsvRow() untuk standarisasi format ekspor berkas.
4. Interface Reportable: Mendefinisikan method String generateSummaryReport() untuk format laporan ringkas.

### Cuplikan Kode Sumber Relevan

#### Definisi Interface Persistable & Reportable
```java
public interface Persistable {
    String toCsvRow();
}

public interface Reportable {
    String generateSummaryReport();
}
```

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Kapan kita harus memilih Abstract Class dibanding Interface?
**Jawaban:**
Pilihlah Abstract Class jika kelas-kelas turunan memiliki hubungan erat ('is-a') dan membutuhkan pembagian kode atribut serta method konkret (non-abstract). Pilihlah Interface jika ingin mendefinisikan kontrak perilaku fungsional ('can-do') lintas kelas yang hierarkinya berbeda.

### Apa yang terjadi jika subclass gagal meng-override method abstrak milik induknya?
**Jawaban:**
Kode akan mengalami error kompilasi (compile error), kecuali subclass tersebut juga dideklarasikan sebagai abstract class.

### Mengapa sebuah kelas diperbolehkan mengimplementasikan banyak interface?
**Jawaban:**
Java tidak mendukung multiple inheritance pada kelas guna menghindari 'Diamond Problem'. Multiple interface inheritance diizinkan karena hanya mewarisi kontrak tanpa benturan implementasi internal.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 7 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
