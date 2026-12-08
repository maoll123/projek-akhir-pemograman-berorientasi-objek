# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 6: POLYMORPHISM, METHOD OVERRIDING, METHOD OVERLOADING, DAN DYNAMIC BINDING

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
1. Mengimplementasikan method overriding untuk memberikan perilaku spesifik pada subclass.
2. Memahami mekanisme Dynamic Binding (Runtime Polymorphism).
3. Menerapkan method overloading pada kelas operasional manifest.
4. Mengelola kumpulan objek berbeda subclass dalam satu polymorphic collection.

---

## 2. DASAR TEORI & PRINSIP OOP
Polymorphism bermakna 'banyak bentuk'. Dalam OOP, polimorfisme memungkinkan pemanggilan method yang sama pada variabel bertipe superclass mengeksekusi implementasi yang berbeda-beda secara otomatis pada saat runtime, bergantung pada objek konkret yang sedang dirujuk (Dynamic Method Dispatch).

Method Overloading adalah pendefinisian method dengan nama sama tetapi daftar parameter berbeda dalam satu kelas (Compile-time Polymorphism).

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Penerapan pada Nusantara Cargo:
1. Method Overriding: Method calculateTotalCost() dan getChargeableWeight() di-override oleh masing-masing subclass:
   - RegularShipment: Berat tertagih = berat aktual; Tarif = berat * tarif dasar.
   - CargoVolumeShipment: Berat tertagih = Max(berat aktual, (P x L x T)/6000); Tarif = (berat tertagih * tarif dasar) + palletHandlingFee.
   - ColdChainShipment: Tarif = berat * (tarif dasar + coolingSurchargePerKg).
2. Method Overloading pada DeliveryManifest:
   - addShipment(Shipment s): Memasukkan paket di antrean akhir.
   - addShipment(Shipment s, boolean priorityFlag): Jika priorityFlag true, paket disisipkan pada index 0 (antrean terdepan).

### Cuplikan Kode Sumber Relevan

#### Perhitungan Polimorfik pada CargoVolumeShipment
```java
@Override
public double getChargeableWeight() {
    double volumetric = (lengthCm * widthCm * heightCm) / 6000.0;
    return Math.max(actualWeightKg, volumetric);
}

@Override
public double calculateTotalCost() {
    return (getChargeableWeight() * baseRatePerKg) + palletHandlingFee;
}
```

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Bagaimana JVM mengetahui method mana yang harus dieksekusi saat runtime?
**Jawaban:**
Melalui mekanisme Dynamic Binding menggunakan Virtual Method Table (vtable). JVM memeriksa tipe riil objek instan yang tersimpan di heap memori, bukan tipe referensi deklarasi variabelnya.

### Apa perbedaan fundamental antara Overriding dan Overloading?
**Jawaban:**
Overriding terjadi pada hubungan warisan (inheritance) di mana nama method dan daftar parameternya harus persis sama; sedangkan Overloading terjadi dalam satu kelas di mana nama method sama tetapi tipe atau jumlah parameternya berbeda.

### Apa keuntungan polymorphic collection pada antarmuka kasir/laporan?
**Jawaban:**
Sistem dapat menampung seluruh jenis kargo dalam satu List<Shipment> dan menghitung total omzet dengan loop sederhana tanpa perlu struktur if-else bertingkat mengecek tipe kelas (instanceof).

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 6 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
