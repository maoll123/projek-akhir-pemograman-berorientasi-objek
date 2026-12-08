# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 3: ENCAPSULATION, ACCESS MODIFIER, GETTER–SETTER, DAN VALIDASI DATA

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
1. Menerapkan prinsip encapsulation dan information hiding pada seluruh atribut entitas.
2. Membatasi akses langsung menggunakan access modifier private.
3. Menyediakan method getter untuk pembacaan dan setter terkontrol untuk modifikasi data.
4. Menambahkan validasi defensif pada setter dan constructor guna mencegah manipulasi nilai tidak valid.

---

## 2. DASAR TEORI & PRINSIP OOP
Encapsulation adalah mekanisme pembungkusan data dan fungsi yang memanipulasinya ke dalam satu unit class dengan menyembunyikan detail implementasi internal (Information Hiding).

Dengan menandai seluruh atribut sebagai 'private', entitas luar tidak dapat mengubah nilai sembarangan. Perubahan hanya diperbolehkan melalui setter yang dilengkapi logika verifikasi integritas data.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Refactoring diterapkan pada seluruh kelas model proyek Nusantara Cargo:
- Atribut pada Customer, Courier, Shipment, dan DeliveryManifest diubah seluruhnya menjadi private.
- Validasi defensif dipasang: Berat aktual harus > 0, tarif dasar harus > 0, kapasitas kendaraan harus > 0, serta string nama dan nomor identitas tidak boleh berupa string kosong atau hanya spasi.

### Cuplikan Kode Sumber Relevan

#### Validasi Defensif pada Setter Courier
```java
public void setMaxCapacityKg(double maxCapacityKg) {
    if (maxCapacityKg <= 0) {
        throw new IllegalArgumentException("Kapasitas armada harus lebih besar dari 0 Kg.");
    }
    this.maxCapacityKg = maxCapacityKg;
}
```

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Mengapa atribut tidak boleh dibiarkan bertipe public?
**Jawaban:**
Atribut bertipe public dapat diubah secara langsung dari luar kelas tanpa melalui mekanisme pengecekan. Hal ini memungkinkan data terkorupsi (misalnya berat paket diset menjadi -50 kg atau nama menjadi null) yang dapat merusak logika perhitungan tarif dan stabilitas sistem.

### Apa perbedaan akses private, default (package-private), protected, dan public?
**Jawaban:**
Private hanya dapat diakses di dalam kelas yang sama; package-private dapat diakses oleh kelas dalam package yang sama; protected dapat diakses dalam package yang sama dan oleh subclass di luar package; sedangkan public dapat diakses bebas dari kelas mana pun.

### Bagaimana cara setter mencegah data sampah masuk ke memori sistem?
**Jawaban:**
Setter memasang kondisi pengecekan (misal: if (weight <= 0) throw new IllegalArgumentException(...)). Jika nilai tidak memenuhi kriteria, eksekusi dihentikan seketika dan state atribut lama tetap dipertahankan.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 3 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
