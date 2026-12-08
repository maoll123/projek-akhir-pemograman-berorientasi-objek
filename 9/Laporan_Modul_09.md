# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 9: IMPLEMENTASI UML CLASS DIAGRAM KE PROGRAM JAVA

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
1. Membaca dan menganalisis simbol stereotipe, visibility, dan asosiasi pada UML Class Diagram.
2. Mentransformasikan notasi UML menjadi sintaks kode program Java secara presisi (1:1).
3. Memastikan keterpaduan relasi pewarisan, implementasi interface, komposisi, dan agregasi.
4. Melakukan verifikasi konsistensi diagram dengan kode aktual proyek.

---

## 2. DASAR TEORI & PRINSIP OOP
UML Class Diagram adalah diagram struktural standar industri rekayasa perangkat lunak yang menggambarkan kelas-kelas dalam sistem, atribut, method, serta hubungan antar-kelas (inheritance, realization, association, aggregation, composition).

Transformasi notasi UML ke Java:
- Visibility: '-' menjadi private, '+' menjadi public, '#' menjadi protected.
- Stereotype: <<interface>> menjadi 'interface', <<abstract>> menjadi 'abstract class'.
- Panah Segitiga Garis Putus: Realization (implements).
- Panah Segitiga Garis Lurus: Generalization (extends).
- Wajik Hitam: Composition (instansiasi internal).
- Wajik Putih: Aggregation (referensi objek dari luar).

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Class Diagram Nusantara Cargo mencakup 15 kelas dan antarmuka yang terbagi dalam paket-paket terstruktur:
- com.nusantaracargo.contract (Persistable, Trackable, Reportable)
- com.nusantaracargo.exception (InvalidShipmentException, OvercapacityException, RouteMismatchException, SpoilageRiskException)
- com.nusantaracargo.model (Customer, Courier, TrackingLog, Shipment, RegularShipment, CargoVolumeShipment, ColdChainShipment, DeliveryManifest)
- com.nusantaracargo.repository (ShipmentRepository, ManifestRepository)
- com.nusantaracargo.ui (CargoJavaFxApp, CargoConsoleUi)

### Bukti Visual & Tangkapan Layar

![Class Diagram Komprehensif Nusantara Cargo](../docs/diagrams/04_class_diagram.png)

*Class Diagram Komprehensif Nusantara Cargo*

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Apa perbedaan class pada UML dan object pada program?
**Jawaban:**
Class pada UML adalah representasi grafis konseptual dari struktur data dan perilaku; sedangkan object pada program adalah entitas fisik yang menempati blok memori riil komputer saat program dijalankan.

### Bagaimana association pada UML diterapkan dalam Java?
**Jawaban:**
Diterapkan dengan menjadikan objek kelas lain sebagai variabel anggota (atribut) pada kelas yang bersangkutan, misalnya atribut 'private Customer sender;' pada kelas Shipment.

### Class mana yang memiliki responsibility paling besar dalam proyek Nusantara Cargo?
**Jawaban:**
Kelas ShipmentRepository dan CargoJavaFxApp. ShipmentRepository bertindak sebagai pengelola koleksi data, validasi duplikasi, dan persistensi berkas; sedangkan CargoJavaFxApp bertanggung jawab atas orkestrasi GUI dan event handling pengguna.

### Apakah kode sumber proyek sudah 100% konsisten dengan UML?
**Jawaban:**
Ya, seluruh nama atribut, tipe data, return value method, access modifier, dan relasi wajik/panah telah diverifikasi sinkron 1:1 antara kode dan diagram.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 9 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
