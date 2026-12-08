# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 2: IMPLEMENTASI CLASS, OBJECT, ATTRIBUTE, METHOD, DAN CONSTRUCTOR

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
1. Mengidentifikasi kandidat class dari domain operasional ekspedisi.
2. Mendefinisikan attribute penampung status dan method pengatur perilaku pada class.
3. Mengimplementasikan constructor berparameter untuk inisialisasi state objek secara valid.
4. Melakukan instansiasi beberapa objek mandiri dan menguji interaksi antar-method.

---

## 2. DASAR TEORI & PRINSIP OOP
Class bertindak sebagai cetak biru (blueprint) yang mendefinisikan tipe data bentukan, sedangkan Object adalah wujud nyata (instansiasi konkret) dari class tersebut yang dialokasikan di dalam memori heap.

Constructor adalah method khusus yang dijalankan secara otomatis saat keyword 'new' dipanggil. Tujuannya adalah memastikan objek lahir dalam keadaan yang konsisten dan seluruh atribut wajib telah terisi.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Pada Sprint 2 proyek Nusantara Cargo, dibangun 3 kelas domain fundamental:
1. Class Customer: Merepresentasikan pelanggan pengirim kargo dengan atribut customerId, name, phoneNumber, dan address.
2. Class Courier: Merepresentasikan kurir armada dengan atribut courierId, name, vehiclePlate, dan maxCapacityKg.
3. Class TrackingLog: Merepresentasikan jejak audit status paket dengan atribut timestamp, location, dan description.

### Cuplikan Kode Sumber Relevan

#### Inisialisasi Objek Customer & Courier
```java
Customer c = new Customer("CST-001", "Budi Santoso", "08123456789", "Jl. Raya Darmo 12, Surabaya");
Courier k = new Courier("CUR-01", "Joko Susilo", "L 9876 AB", 500.0);
```

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Apa perbedaan class dan object?
**Jawaban:**
Class adalah definisi struktural atau konsep abstrak (blueprint), sedangkan Object adalah entitas nyata hasil instansiasi class yang menempati memori dan memiliki state nilai spesifik.

### Mengapa constructor berparameter lebih disukai dibanding mengisi atribut secara manual satu per satu?
**Jawaban:**
Constructor berparameter menjamin bahwa objek langsung memiliki nilai atribut yang lengkap dan valid saat pertama kali diciptakan, mencegah kondisi objek kosong (null state) atau setengah terisi yang berisiko memicu NullPointerException.

### Bagaimana objek-objek mandiri dalam proyek Nusantara Cargo dibedakan identitasnya?
**Jawaban:**
Objek dibedakan berdasarkan atribut identitas unik (Unique Identifier) yang tidak boleh kembar, seperti customerId ('CST-001'), courierId ('CUR-01'), dan trackingNumber ('EXP-2026-001').

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 2 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
