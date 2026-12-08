# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 11: COLLECTION DAN PENGELOLAAN KUMPULAN OBJEK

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
1. Memahami perbedaan antara entitas tunggal (Shipment) dan koleksi penampung objek (List<Shipment>).
2. Mengimplementasikan struktur data dinamis ArrayList untuk menampung objek domain ekspedisi secara efisien.
3. Menerapkan operasi CRUD (Create, Read, Update, Delete) lengkap pada koleksi objek.
4. Membangun logika pencarian dan filtering berbasis kode unik resi serta tanggal pengiriman.
5. Menjamin integritas data internal koleksi melalui teknik defensive copying.

---

## 2. DASAR TEORI & PRINSIP OOP
Dalam Java, Java Collections Framework (JCF) menyediakan sekumpulan antarmuka dan kelas untuk mengelola sekelompok objek di memori secara dinamis tanpa batasan ukuran tetap seperti array primitif.

Antarmuka List<E> merepresentasikan urutan elemen (sequence) berindeks yang memperbolehkan elemen duplikat. Kelas ArrayList<E> mengimplementasikan List menggunakan array internal yang dapat membesar secara otomatis (resizable array), menawarkan akses elemen instan berdasarkan indeks dengan kompleksitas waktu O(1).

Penerapan prinsip Clean Code mewajibkan encapsulation terhadap collection internal: kelas pemilik data tidak boleh mengembalikan referensi langsung ke koleksi aslinya, melainkan mengembalikan salinan baru (new ArrayList<>(list)) atau unmodifiable view (Collections.unmodifiableList(list)) agar pihak luar tidak dapat mengubah koleksi tanpa melalui method validasi resmi.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Pada proyek Nusantara Cargo, pengelolaan koleksi diimplementasikan secara tersentralisasi pada kelas ShipmentRepository dan DeliveryManifest:
1. Koleksi Master Pengiriman:
   - Dideklarasikan sebagai 'private List<Shipment> shipments = new ArrayList<>();' di dalam ShipmentRepository.
   - Method addShipment(Shipment s): Memvalidasi keberadaan resi melalui existsByTrackingNumber(s.getTrackingNumber()). Jika resi sudah terdaftar, data ditolak guna mencegah duplikasi.
   - Method findByTrackingNumber(String resi): Menggunakan Java Stream API 'shipments.stream().filter(s -> s.getTrackingNumber().equalsIgnoreCase(resi)).findFirst()' yang mengembalikan Optional<Shipment>.
   - Method removeShipment(String resi): Menghapus paket dari koleksi dan mengembalikan status boolean.
   - Method getAllShipments(): Mengembalikan 'new ArrayList<>(this.shipments)' sebagai defensive copying.
2. Koleksi Riwayat Audit Log:
   - Setiap objek Shipment memiliki koleksi internal 'private List<TrackingLog> logs = new ArrayList<>();'.
   - Method addExistingTrackingLog(TrackingLog log) dan getTrackingHistory() mengelola urutan kronologis perjalanan paket.
3. Koleksi Muatan Manifest Kurir:
   - Di dalam DeliveryManifest, terdapat 'private List<Shipment> shipments = new ArrayList<>();' yang memuat paket-paket yang ditugaskan ke armada tertentu.

### Cuplikan Kode Sumber Relevan

#### Operasi CRUD & Pencarian pada ShipmentRepository
```java
public void addShipment(Shipment shipment) {
    if (shipment == null) throw new IllegalArgumentException("Paket tidak boleh null.");
    if (existsByTrackingNumber(shipment.getTrackingNumber())) {
        throw new IllegalArgumentException("Paket dengan no resi " + shipment.getTrackingNumber() + " sudah ada!");
    }
    shipments.add(shipment);
    this.hasUnsavedChanges = true;
}

public Optional<Shipment> findByTrackingNumber(String trackingNumber) {
    return shipments.stream()
            .filter(s -> s.getTrackingNumber().equalsIgnoreCase(trackingNumber.trim()))
            .findFirst();
}

public List<Shipment> getAllShipments() {
    return new ArrayList<>(this.shipments); // Defensive Copying
}
```

### Bukti Visual & Tangkapan Layar

![Dashboard Pengelolaan Tabel Koleksi Kargo](../docs/screenshots/01_dashboard_utama.png)

*Dashboard Pengelolaan Tabel Koleksi Kargo*

![Manifest Kurir Menampung Kumpulan Paket Koleksi](../docs/screenshots/05_manifest_sukses_dan_tracking.png)

*Manifest Kurir Menampung Kumpulan Paket Koleksi*

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Apa perbedaan mendasar antara Buku/Shipment dan List<Buku>/List<Shipment>?
**Jawaban:**
Shipment merepresentasikan satu entitas tunggal spesifik yang memiliki atribut individual (seperti satu paket dengan no resi, berat, dan penerima tertentu). Sedangkan List<Shipment> adalah struktur data penampung (container) dinamis yang mengelompokkan nol atau banyak objek Shipment dalam satu wadah koleksi.

### Mengapa indeks list kurang tepat dijadikan sebagai identitas tetap sebuah paket/buku?
**Jawaban:**
Indeks pada List bersifat volatil dan posisional. Jika ada elemen yang dihapus di tengah antrean (misalnya paket pada indeks ke-0 dihapus), maka seluruh elemen berikutnya akan bergeser maju sehingga indeksnya berubah. Identitas tetap sebuah objek harus menggunakan atribut unik domain yang tidak pernah berubah, seperti nomor resi (trackingNumber).

### Mengapa pengecekan kode/resi duplikat dilakukan sebelum proses add() dieksekusi?
**Jawaban:**
Untuk menjamin integritas data (prinsip uniqueness). Jika pengecekan dilakukan setelah add(), state koleksi sempat berada dalam kondisi korup dengan adanya dua data kembar. Pengecekan sebelum add() memastikan operasi bersifat atomik: data hanya masuk jika validitasnya terjamin.

### Apa risiko fatal jika collection internal dapat diubah secara langsung oleh class lain?
**Jawaban:**
Jika method getter mengembalikan referensi langsung (misal: return this.shipments;), kelas eksternal dapat memanggil method seperti .clear() atau .add(null) secara sembarangan di luar kontrol ShipmentRepository. Hal ini membypass seluruh aturan validasi bisnis, merusak flag perubahan data, dan dapat mengakibatkan kegagalan operasional sistem.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 11 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
