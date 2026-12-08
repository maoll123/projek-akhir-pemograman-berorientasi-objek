# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 4: RELASI ANTAROBJECT: ASSOCIATION, AGGREGATION, DAN COMPOSITION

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
1. Memahami perbedaan karakteristik hubungan Association, Aggregation, dan Composition.
2. Mengimplementasikan objek sebagai atribut pada kelas lain (has-a relationship).
3. Memodelkan siklus hidup (lifecycle) objek sesuai domain bisnis logistik.
4. Menyusun Entity-Relationship Diagram (ERD) dan Class Diagram relasi objek.

---

## 2. DASAR TEORI & PRINSIP OOP
Dalam OOP, hubungan 'has-a' terbagi menjadi 3 tingkatan:
1. Association: Hubungan struktural umum dua arah atau satu arah tanpa kepemilikan mutlak.
2. Aggregation: Hubungan kepemilikan yang bersifat longgar (independen). Jika objek induk dihapus, objek bagian (anak) tetap eksis mandiri di memori.
3. Composition: Hubungan kepemilikan yang bersifat mengikat penuh (dependent). Siklus hidup objek anak bergantung mutlak pada objek induk. Jika induk dihapus, anak otomatis ikut musnah.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Penerapan pada sistem Nusantara Cargo:
1. Association: Shipment berasosiasi dengan Customer (Shipment memiliki referensi sender bertipe Customer).
2. Composition: Shipment memiliki List<TrackingLog>. Log riwayat perjalanan paket dibuat dan dikelola di dalam objek Shipment. Ketika objek Shipment dimusnahkan, seluruh riwayat TrackingLog miliknya ikut terhapus otomatis.
3. Aggregation: DeliveryManifest memiliki List<Shipment> dan satu objek Courier. Hubungan ini agregasi karena paket kargo tetap eksis secara independen di dalam ShipmentRepository meskipun kargo dikeluarkan dari manifest truk (unload).

### Cuplikan Kode Sumber Relevan

#### Penerapan Komposisi TrackingLog
```java
public class Shipment {
    private List<TrackingLog> logs = new ArrayList<>();

    public void addTrackingUpdate(String location, String description) {
        logs.add(new TrackingLog(location, description));
    }
}
```

### Bukti Visual & Tangkapan Layar

![Entity-Relationship Diagram Nusantara Cargo](../docs/diagrams/02_erd_diagram.png)

*Entity-Relationship Diagram Nusantara Cargo*

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Apa perbedaan praktis antara Komposisi dan Agregasi?
**Jawaban:**
Pada Komposisi, objek bagian tidak dapat hidup tanpa objek induknya (siklus hidup terikat penuh). Pada Agregasi, objek bagian dapat hidup mandiri dan eksis di luar objek induknya.

### Mengapa relasi antara Shipment dan TrackingLog dikategorikan sebagai Komposisi?
**Jawaban:**
Karena catatan riwayat perjalanan (misal: 'Paket tiba di Hub Waru') tidak memiliki arti atau kegunaan tersendiri tanpa adanya paket bersangkutan. Log audit tersebut sepenuhnya milik satu paket khusus.

### Bagaimana Agregasi pada DeliveryManifest menguntungkan kurir dalam operasional?
**Jawaban:**
Kurir dapat memuat paket ke dalam manifest, lalu jika ada paket yang salah rute atau batal kirim, kurir dapat menghapus kargo dari manifest tanpa menghapus data master paket dari sistem database.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 4 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
