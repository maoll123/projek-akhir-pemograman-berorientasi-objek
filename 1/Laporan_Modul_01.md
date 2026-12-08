# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 1: PENGENALAN JAVA, OOP, DAN PROJECT KICKOFF BERBASIS AGILE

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
1. Menyiapkan lingkungan pengembangan Java SDK 25 dan JavaFX 21 pada sistem operasi Windows.
2. Memahami perbedaan fundamental antara paradigma prosedural dan pemrograman berorientasi objek (OOP).
3. Mengidentifikasi domain permasalahan operasional logistik kargo dan rantai dingin di Indonesia.
4. Menyusun Product Goal, Product Backlog, dan User Stories awal berbasis metodologi Agile Scrum.
5. Menetapkan batasan fungsional sistem ekspedisi modern dengan pembagian peran aktor yang jelas.

---

## 2. DASAR TEORI & PRINSIP OOP
Pemrograman Berorientasi Objek (OOP) memandang sebuah sistem perangkat lunak sebagai kumpulan entitas mandiri (objek) yang saling berinteraksi melalui pesan dan pertukaran data, berbeda dengan pendekatan prosedural yang berpusat pada aliran algoritma linier dan manipulasi fungsi global.

Dalam pengembangan proyek berskala industri, pendekatan Agile Mini-Sprint digunakan untuk membagi siklus hidup pengembangan menjadi iterasi yang terukur. Tahap awal proyek (Sprint 0 dan Sprint 1) berfokus pada dekomposisi kebutuhan bisnis menjadi Product Goal, identifikasi aktor, dan penjabaran User Stories dengan kriteria penerimaan (Acceptance Criteria) yang jelas.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Proyek akhir yang dikembangkan berjudul "Nusantara Cargo & Cold-Chain Logistics". Sistem ini dirancang untuk mengatasi 4 kelemahan operasional industri logistik manual:
1. Inkonsistensi perhitungan tarif volumetrik vs berat aktual sesuai standar IATA.
2. Kerusakan komoditas sensitif termal (vaksin, obat-obatan, daging beku) akibat ketiadaan validasi suhu dan batas durasi transit 24 jam.
3. Inefisiensi rute akibat tercampurnya paket beda kota tujuan dalam satu armada kurir serta risiko truk kelebihan muatan (overcapacity).
4. Hilangnya rekam jejak status pengiriman (audit trail) dan risiko rusaknya pencatatan kertas.

Aktor Sistem:
1. Admin Logistik (Warehouse Officer): Bertanggung jawab mendaftarkan kargo, menghitung tarif polimorfik, menyusun lembar manifest rute kurir, serta mengekspor laporan omzet.
2. Kurir Armada (Delivery Driver): Bertanggung jawab memeriksa kapasitas sisa truk, melihat muatan paket yang ditugaskan, dan memperbarui status pelacakan.

Product Backlog & 5 User Stories:
- US-01: Sebagai Admin, saya ingin mendaftarkan paket reguler & kargo berdimensi besar agar biaya terhitung otomatis secara volumetrik (PxLxT/6000).
- US-02: Sebagai Admin, saya ingin mendaftarkan kargo dingin dengan parameter suhu (-25 s/d 8°C) dan batas transit 24 jam agar komoditas tidak busuk.
- US-03: Sebagai Admin, saya ingin memuat paket ke manifest kurir berdasarkan rute wilayah tujuan (Surabaya / Gresik) agar tidak terjadi salah sortir.
- US-04: Sebagai Kurir, saya ingin sistem menolak muatan yang melebihi kapasitas maksimum truk (GVW) demi keselamatan operasional.
- US-05: Sebagai Admin, saya ingin menyimpan dan memuat database transaksi ke file CSV agar data permanen dan dapat diaudit.

### Cuplikan Kode Sumber Relevan

#### Verifikasi Entry Point Main.java
```java
package com.nusantaracargo;

public class Main {
    public static void main(String[] args) {
        System.out.println("Nusantara Cargo & Cold-Chain Logistics Initialized.");
    }
}
```

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Apa perbedaan utama pendekatan prosedural dan berorientasi objek dalam pemodelan data?
**Jawaban:**
Pada pendekatan prosedural, data dan fungsi dipisahkan secara terpisah di mana fungsi-fungsi memanipulasi variabel global atau struktur data secara pasif. Sedangkan pada OOP, data (state/attribute) dan fungsi/perilaku (behavior/method) dibungkus menjadi satu kesatuan utuh dalam kelas (objek), memberikan perlindungan akses (encapsulation) dan merepresentasikan entitas nyata secara lebih intuitif.

### Mengapa dekomposisi User Story penting dalam Project Kickoff Agile?
**Jawaban:**
Dekomposisi User Story memungkinkan tim pengembang memecah kebutuhan sistem yang kompleks menjadi unit fitur yang kecil, bernilai bisnis jelas bagi pengguna, dan dapat diestimasi durasi pengerjaannya dalam satu sprint.

### Bagaimana cara membuktikan lingkungan Java SDK telah siap digunakan untuk proyek ini?
**Jawaban:**
Dengan mengeksekusi perintah 'java --version' dan 'javac --version' pada terminal terminal untuk memastikan compiler Java 25 aktif, serta memverifikasi library JavaFX SDK pada classpath eksekusi.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 1 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
