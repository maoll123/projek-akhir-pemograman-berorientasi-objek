# LAPORAN PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK
## MODUL 13: INTEGRASI APLIKASI BERBASIS MENU DAN PENGUJIAN FUNGSIONAL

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
1. Mengintegrasikan seluruh komponen domain logic, exception, repository, dan antarmuka pengguna.
2. Menerapkan pemisahan tanggung jawab (Separation of Concerns) antara layer UI JavaFX dan domain model OOP.
3. Membangun antarmuka grafis desktop (GUI) yang interaktif, responsif, dan rapi menggunakan JavaFX layout.
4. Menerapkan event handling asinkron untuk eksekusi tombol registrasi, pemuatan manifest, dan ekspor laporan.
5. Memasang indikator visual status perubahan data (unsaved changes indicator) untuk mencegah data loss.

---

## 2. DASAR TEORI & PRINSIP OOP
Dalam rekayasa perangkat lunak modern, integrasi aplikasi berbasis antarmuka grafis (GUI) mengadopsi pola pemisahan arsitektur seperti Model-View-Controller (MVC). Prinsip utama pola ini adalah bahwa layer tampilan (View/UI) tidak boleh mengandung logika bisnis inti (Domain Logic).

UI hanya bertugas menerima input dari pengguna, menampilkan data, dan mendelegasikan perintah eksekusi ke model atau repository. Seluruh kalkulasi tarif, validasi rute, dan aturan bisnis tetap berada di dalam domain object.

JavaFX menyediakan pustaka komponen layout yang kaya (BorderPane, VBox, HBox, GridPane, ScrollPane) dan binding data reaktif melalui ObservableList yang secara otomatis memperbarui tampilan TableView saat data koleksi berubah.

---

## 3. IMPLEMENTASI PADA PROYEK NUSANTARA CARGO
Pada proyek Nusantara Cargo, integrasi GUI diimplementasikan pada kelas CargoJavaFxApp (package com.nusantaracargo.ui):
1. Struktur Layout Antarmuka:
   - Menggunakan BorderPane sebagai root container.
   - Header Bar Atas: Memuat logo 'NUSANTARA CARGO', tombol 'Simpan ke CSV', tombol 'Muat Ulang CSV', tombol 'Laporan Rekap', serta Label status reaktif ('Saved' hijau vs 'Ada Perubahan Belum Disimpan' kuning).
   - Area Tengah: Dibungkus dengan satu ScrollPane utama ('setFitToWidth(true)') untuk menjamin seluruh form dan tabel terlihat sempurna tanpa terpotong pada berbagai resolusi layar laptop.
   - Panel Kiri: Form pendaftaran kargo dengan deteksi dinamis. Jika pengguna memilih tipe kargo 'Cold-Chain', field input suhu target dan batas jam transit otomatis dimunculkan.
   - Panel Kanan: Lembar penugasan manifest kurir dengan visual progress bar kapasitas muatan truk.
   - Panel Bawah: TableView interaktif yang menampilkan database seluruh paket aktif lengkap dengan badge status berwarna.
2. Validasi & Event Handling Defensif:
   - Handler pendaftaran membungkus input dengan blok try-catch. Jika terjadi kesalahan input (angka format salah atau string kosong), sistem memunculkan Alert Dialog ERROR tanpa membiarkan aplikasi crash.

### Cuplikan Kode Sumber Relevan

#### Pemisahan Tanggung Jawab & Event Handling pada CargoJavaFxApp
```java
private void handleRegisterShipment() {
    try {
        String resi = txtResi.getText().trim();
        String kota = txtKota.getText().trim();
        double berat = Double.parseDouble(txtBerat.getText().trim());
        double tarif = Double.parseDouble(txtTarif.getText().trim());
        int transit = Integer.parseInt(txtTransit.getText().trim());

        Customer pengirim = new Customer("CST-" + System.currentTimeMillis() % 1000,
                txtPengirim.getText().trim(), "0812345678", txtAlamat.getText().trim());

        Shipment shipment;
        String type = comboType.getValue();
        if ("Cold-Chain".equals(type)) {
            double suhu = Double.parseDouble(txtSuhu.getText().trim());
            shipment = new ColdChainShipment(resi, pengirim, txtPenerima.getText().trim(), kota, berat, tarif, transit, suhu, 3000.0);
        } else {
            shipment = new RegularShipment(resi, pengirim, txtPenerima.getText().trim(), kota, berat, tarif, transit);
        }

        shipmentRepo.addShipment(shipment);
        observableShipments.setAll(shipmentRepo.getAllShipments());
        updateKpiCards();
        updateStatusIndicator();
        showInfoAlert("Sukses", "Paket kargo " + resi + " berhasil didaftarkan ke sistem!");
    } catch (NumberFormatException nfe) {
        showErrorAlert("Kesalahan Format", "Pastikan berat, tarif, dan durasi transit diisi dengan angka valid!");
    } catch (Exception ex) {
        showErrorAlert("Validasi Ditolak", ex.getMessage());
    }
}
```

### Bukti Visual & Tangkapan Layar

![Tampilan Antarmuka Desktop GUI JavaFX Nusantara Cargo](../docs/screenshots/01_dashboard_utama.png)

*Tampilan Antarmuka Desktop GUI JavaFX Nusantara Cargo*

![Bukti Penambahan Kargo dan Pembaruan KPI Indikator](../docs/screenshots/03_sukses_input_kargo.png)

*Bukti Penambahan Kargo dan Pembaruan KPI Indikator*

---

## 4. JAWABAN PERTANYAAN EVALUASI
### Mengapa aturan validasi domain dan kode unik tetap harus ditempatkan di kelas domain/repository, bukan di event handler UI?
**Jawaban:**
Karena antarmuka pengguna (UI) bersifat dapat diganti kapan saja (misalnya berpindah dari Console UI ke JavaFX GUI atau Web API). Jika validasi diletakkan di UI, logika bisnis tersebut akan hilang saat layer antarmuka diganti, dan sistem menjadi rentan terhadap bypass validasi. Validasi di domain model menjamin integritas bisnis terlindungi di mana pun kode dipanggil.

### Mengapa status perubahan data (hasUnsavedChanges) hanya boleh direset menjadi false setelah penyimpanan berhasil?
**Jawaban:**
Karena jika status direset sebelum proses penulisan file selesai atau saat penulisan mengalami kegagalan (misalnya disk penuh atau akses ditolak), pengguna akan tertipu mengira datanya telah aman tersimpan di disk padahal data baru masih menggantung di RAM. Status hanya boleh disetel hijau (Saved) setelah BufferedWriter berhasil melakukan flush dan close.

### Apa akibatnya jika penanganan exception di UI tidak memunculkan pesan yang deskriptif?
**Jawaban:**
Pengguna operasional akan kebingungan mengapa aksi mereka ditolak. Pesan error yang informatif (misal: 'Pemuatan Ditolak! Paket tujuan Gresik tidak dapat dimuat ke manifest khusus wilayah Surabaya') memberikan panduan langsung bagi kurir untuk mengoreksi kesalahannya.

### Mengapa pengujian setiap fitur satuan perlu dilengkapi dengan pengujian alur penggunaan menyeluruh (end-to-end)?
**Jawaban:**
Pengujian unit hanya membuktikan method bekerja secara terisolasi. Pengujian end-to-end membuktikan bahwa seluruh komponen (UI -> Controller -> Repository -> Model -> Exception -> File I/O) mampu berkomunikasi dan bekerja sama secara harmonis dalam skenario operasional nyata.

---

## 5. REFLEKSI SPRINT & KESIMPULAN
Pada praktikum Modul 13 ini, seluruh konsep dan batasan rubrik berhasil diimplementasikan secara komprehensif ke dalam proyek sistem ekspedisi *Nusantara Cargo & Cold-Chain Logistics*. Implementasi ini memenuhi standar *Clean Code*, defensif terhadap manipulasi data eksternal, serta terintegrasi harmonis dengan seluruh komponen arsitektur PBO lainnya.
