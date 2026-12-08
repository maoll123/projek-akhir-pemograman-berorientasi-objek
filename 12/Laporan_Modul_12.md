# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 12: PENYIMPANAN DAN PEMBACAAN DATA KE FILE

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
1. Mengimplementasikan persistensi data transaksional ke media penyimpanan sekunder (file sistem).
2. Merancang format file Comma-Separated Values (CSV) terstruktur beserta representasi atribut khusus subclass.
3. Menerapkan pembacaan file streaming menggunakan BufferedReader dan penulisan berkas menggunakan BufferedWriter.
4. Menjalankan validasi ulang aturan domain saat merekonstruksi objek dari baris teks file CSV.
5. Menangani anomali file I/O (FileNotFoundException, IOException, corrupt format) secara aman tanpa merusak data memori.
6. Membangun mekanisme deteksi perubahan yang belum disimpan (unsaved changes indicator).

---

## 2. DASAR TEORI & PRINSIP OOP
Persistensi adalah kemampuan data untuk bertahan melampaui siklus hidup eksekusi program. Data yang berada di dalam koleksi memori (RAM) bersifat volatil dan akan hilang seketika saat aplikasi dimatikan. Untuk mempertahankan data, informasi harus dituliskan ke dalam berkas permanen di media penyimpanan (storage).

Dalam sistem berbasis teks, format CSV (Comma-Separated Values) banyak digunakan karena sifatnya yang human-readable, mudah diinspeksi, dan kompatibel dengan berbagai aplikasi analitik data.

Saat membaca data dari file teks kembali ke dalam memori, sistem tidak boleh mempercayai isi file secara buta (zero-trust input). Seluruh token data harus divalidasi ulang melalui parsing dan pemanggilan constructor/setter resmi kelas model agar state objek tetap konsisten.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Pada proyek Nusantara Cargo, persistensi berkas diatur dalam kelas ShipmentRepository dan antarmuka Persistable:
1. Antarmuka Persistable:
   - Dideklarasikan dalam package 'com.nusantaracargo.contract' dengan method tunggal 'String toCsvRow();'.
   - RegularShipment, CargoVolumeShipment, dan ColdChainShipment meng-override method ini untuk menghasilkan baris CSV yang memuat atribut umum, atribut spesifik subclass, dan serialisasi riwayat log.
2. Struktur Format Berkas 'data/shipments.csv':
   - Format: trackingNumber, senderId, senderName, senderPhone, senderAddress, receiverName, destinationCity, actualWeightKg, baseRatePerKg, transitHours, createdDate, shipmentType, specificField1, specificField2, specificField3, serializedLogs
3. Mekanisme Penulisan (saveToFile):
   - Menggunakan 'BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))'.
   - Menulis baris header, lalu melakukan iterasi polimorfik terhadap seluruh objek Shipment dengan memanggil 's.toCsvRow()'.
   - Setelah penulisan selesai, flag 'hasUnsavedChanges' diset menjadi false.
4. Mekanisme Pembacaan (loadFromFile):
   - Menggunakan 'BufferedReader reader = new BufferedReader(new FileReader(filePath))'.
   - Membaca baris demi baris, melewati header, lalu memecah string dengan delimiter koma.
   - Menganalisis token shipmentType untuk menginstansiasi subclass yang tepat (REGULAR, VOLUME, atau COLD_CHAIN).
   - Memulihkan riwayat TrackingLog yang diserialisasi dengan pemisah titik koma ';'.
   - Jika terjadi error pada baris tertentu, baris tersebut dilewati tanpa mengorbankan baris data lainnya.

### Cuplikan Kode Sumber Relevan

#### Implementasi Baca-Tulis Berkas CSV pada ShipmentRepository
```java
public void saveToFile(String filePath) throws IOException {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
        writer.write("trackingNumber,senderId,senderName,senderPhone,senderAddress,receiverName,destinationCity,actualWeightKg,baseRatePerKg,transitHours,createdDate,shipmentType,specific1,specific2,specific3,logs");
        writer.newLine();
        for (Shipment s : shipments) {
            writer.write(s.toCsvRow());
            writer.newLine();
        }
        this.hasUnsavedChanges = false;
    }
}

public int loadFromFile(String filePath) throws IOException {
    List<Shipment> loaded = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
        String line = reader.readLine(); // Skip Header
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            Shipment s = parseCsvLine(line);
            if (s != null) loaded.add(s);
        }
    }
    this.shipments = loaded;
    this.hasUnsavedChanges = false;
    return loaded.size();
}
```

### Bukti Visual & Tangkapan Layar

![Dialog Konfirmasi Sukses Simpan ke File CSV](../docs/screenshots/06_simpan_csv.png)

*Dialog Konfirmasi Sukses Simpan ke File CSV*

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Apa perbedaan mendasar antara data yang tersimpan di dalam collection dan data di dalam file?
**Jawaban:**
Data di dalam collection tersimpan di memori utama (RAM), bersifat volatil (sementara), dan memiliki kecepatan akses nanodetik tetapi akan lenyap seketika saat program berhenti. Sedangkan data di dalam file tersimpan di media penyimpanan sekunder (SSD/HDD), bersifat persisten (permanen), dan dapat dibaca kembali saat komputer dinyalakan ulang.

### Mengapa data yang dibaca dari file tetap wajib divalidasi ulang saat proses pembentukan objek?
**Jawaban:**
Karena file eksternal dapat diubah, dirusak, atau disunting secara manual oleh pihak luar di luar kontrol aplikasi. Jika data file tidak divalidasi, baris data yang cacat (seperti berat bernilai negatif atau format tanggal salah) akan masuk ke memori sistem dan merusak logika perhitungan tarif.

### Apa risiko fatal jika koleksi di memori dikosongkan (clear) sebelum seluruh isi file selesai diverifikasi?
**Jawaban:**
Jika koleksi internal dikosongkan di awal proses pemuatan dan di tengah jalan file ternyata korup atau terjadi IOException, maka data lama yang valid sudah terlanjur musnah sedangkan data baru gagal dimuat. Solusi terbaik adalah membaca data file ke dalam temporary list terlebih dahulu; jika seluruh baris berhasil diparsing tanpa error fatal, barulah koleksi master diperbarui secara atomik.

### Mengapa fitur simpan harus dipanggil kembali setiap kali data kargo diubah atau ditambahkan?
**Jawaban:**
Karena perubahan yang dilakukan di antarmuka hanya memodifikasi objek di dalam memori RAM. Jika pengguna tidak melakukan sinkronisasi simpan ke file CSV, seluruh transaksi kargo baru yang didaftarkan akan hilang ketika jendela aplikasi ditutup.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 12 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
