# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 5: INHERITANCE, GENERALIZATION, SUPERCLASS, DAN SUBCLASS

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
1. Mengidentifikasi atribut dan perilaku serupa dari beberapa kelas untuk proses generalisasi.
2. Membentuk superclass tunggal yang menaungi karakteristik bersama.
3. Membuat subclass menggunakan keyword 'extends' untuk mewakili entitas spesialis.
4. Menerapkan constructor chaining menggunakan keyword 'super'.

---

## 2. DASAR TEORI & PRINSIP OOP
Inheritance (pewarisan) memungkinkan sebuah class baru (subclass) mewarisi seluruh atribut dan method non-private dari class yang telah ada (superclass). Konsep ini merepresentasikan hubungan 'is-a' dan mendorong penggunaan kembali kode (code reusability) serta eliminasi redundansi.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Proyek Nusantara Cargo menerapkan generalisasi dari 3 jenis layanan ekspedisi:
- Superclass: Shipment (menyimpan trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, transitHours).
- Subclass 1: RegularShipment extends Shipment (pengiriman paket standar).
- Subclass 2: CargoVolumeShipment extends Shipment (menambahkan dimensi lengthCm, widthCm, heightCm, dan palletHandlingFee).
- Subclass 3: ColdChainShipment extends Shipment (menambahkan targetTempCelsius dan coolingSurchargePerKg).

### Cuplikan Kode Sumber Relevan

#### Implementasi Subclass ColdChainShipment
```java
public class ColdChainShipment extends Shipment {
    private double targetTempCelsius;
    private double coolingSurchargePerKg;

    public ColdChainShipment(String trackingNumber, Customer sender, String receiverName,
                              String destinationCity, double actualWeightKg, double baseRatePerKg,
                              int transitHours, double targetTempCelsius, double coolingSurchargePerKg) {
        super(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, transitHours);
        this.targetTempCelsius = targetTempCelsius;
        this.coolingSurchargePerKg = coolingSurchargePerKg;
    }
}
```

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Apa fungsi keyword 'super' pada baris pertama constructor subclass?
**Jawaban:**
Keyword 'super(...)' memanggil constructor milik superclass untuk menginisialisasi atribut-atribut umum yang didefinisikan pada superclass sebelum subclass menginisialisasi atribut khususnya sendiri.

### Kapan inheritance TIDAK boleh digunakan?
**Jawaban:**
Inheritance tidak boleh digunakan jika hubungan antar-kelas bukan merupakan 'is-a' (misal: Truk bukan merupakan Supir, melainkan Truk memiliki Supir yang merupakan hubungan 'has-a' / Agregasi). Penggunaan inheritance yang dipaksakan melanggar Liskov Substitution Principle.

### Apa keuntungan membagi kargo menjadi subclass terpisah?
**Jawaban:**
Menghindari pembuatan satu kelas raksasa (God Class) yang penuh dengan atribut opsional null, serta memudahkan penambahan kategori kargo baru tanpa mengubah kode kelas kargo yang sudah stabil.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 5 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
