# LAPORAN TUGAS AKHIR PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK

# SISTEM MANAJEMEN EKSPEDISI & LOGISTIK KARGO (NUSANTARA CARGO & COLD-CHAIN LOGISTICS) BERBASIS JAVAFX DENGAN PENERAPAN ARSITEKTUR OBJECT-ORIENTED PROGRAMMING

**Disusun Oleh:**  
**Nama:** Ahmad Yasar Maulana Dais  
**NRP:** 3125522018  
**Program Studi:** D3 Teknik Informatika  
**Departemen:** Teknik Informatika dan Komputer  
**Institusi:** Politeknik Elektronika Negeri Surabaya (PENS)  
**Tahun Ajaran:** 2026/2027  

---

## DAFTAR ISI
1. [Judul & Identitas Proyek](#1-judul--identitas-proyek)
2. [Latar Belakang & Permasalahan](#2-latar-belakang--permasalahan)
3. [Metode Pengembangan & Arsitektur OOP](#3-metode-pengembangan--arsitektur-oop)
4. [Perancangan Sistem (UML Diagrams)](#4-perancangan-sistem-uml-diagrams)
   - 4.1 Use Case Diagram
   - 4.2 Entity-Relationship Diagram (ERD)
   - 4.3 Activity Diagram
   - 4.4 Class Diagram Komprehensif
5. [Hasil Demo & Pengujian Aplikasi](#5-hasil-demo--pengujian-aplikasi)
   - 5.1 Demonstrasi 6 Kondisi Operasional (Screenshot Asli Aplikasi)
   - 5.2 Tabel 12 Skenario Pengujian Fungsional (Test Matrix)
6. [Kesimpulan & Saran Pengembangan](#6-kesimpulan--saran-pengembangan)

---

## 1. Judul & Identitas Proyek
- **Judul Proyek:** *Sistem Manajemen Ekspedisi & Logistik Kargo (Nusantara Cargo & Cold-Chain Logistics) Berbasis JavaFX dengan Penerapan Arsitektur Object-Oriented Programming*
- **Pengembang:** Ahmad Yasar Maulana Dais (NRP: 3125522018)
- **Mata Kuliah:** Praktikum Pemrograman Berorientasi Objek (PBO)
- **Program Studi:** D3 Teknik Informatika, PENS PSDKU Sumenep
- **Teknologi:** Java SE 21/25 (Pure Standard Library) + JavaFX 21.0.6 (OpenJFX Windows x64)

---

## 2. Latar Belakang & Permasalahan

Industri ekspedisi modern di Indonesia menghadapi tantangan geografis kepulauan yang sangat dinamis. Pengiriman kargo tidak hanya sekadar memindahkan paket dari kota asal ke kota tujuan, melainkan memerlukan manajemen operasional yang cermat menyangkut penghitungan dimensi volume, penanganan komoditas sensitif suhu, alokasi armada kurir per wilayah, dan integritas pencatatan riwayat transit.

Dalam studi kasus **Nusantara Cargo**, terdapat **4 permasalahan operasional utama** yang diselesaikan melalui pendekatan arsitektur berorientasi objek:

1. **Penghitungan Beban Tertagih Volumetrik ($P \times L \times T / 6000$):**
   Barang kargo berbobot ringan namun berukuran besar (seperti kapas, furnitur, atau perlengkapan elektronik) memakan kapasitas ruang truk secara signifikan. Sistem logistik konvensional yang hanya menimbang berat aktual (*actual weight*) berpotensi merugikan pihak ekspedisi. Nusantara Cargo menerapkan standardisasi IATA di mana kargo dikenakan biaya berdasarkan nilai terbesar antara berat fisik dan berat volumetrik:
   $$\text{Volumetric Weight (kg)} = \frac{\text{Panjang (cm)} \times \text{Lebar (cm)} \times \text{Tinggi (cm)}}{6000}$$
   $$\text{Chargeable Weight} = \max(\text{Actual Weight}, \text{Volumetric Weight})$$

2. **Risiko Kerusakan Produk Termal Rantai Pendingin (*Cold-Chain Spoilage Risk*):**
   Komoditas farmasi (vaksin, serum darah) dan bahan pangan segar beku membutuhkan kontrol suhu ketat (antara $-25.0^\circ\text{C}$ hingga $8.0^\circ\text{C}$) serta batasan durasi transit maksimal $\le 24$ jam. Keterlambatan di atas 24 jam menyebabkan es pendingin mencair dan merusak muatan biologis. Sistem wajib mencegah pendaftaran paket berisiko melalui pelemparan eksepsi khusus (`SpoilageRiskException`).

3. **Pengelompokan Rute Wilayah (*Zone-Based Manifest Routing*) & Kapasitas Armada:**
   Untuk efisiensi operasional pengiriman darat, setiap armada kurir van/truk ditugaskan secara eksklusif untuk satu area rute tertentu (misalnya `MNF-SUB-01` khusus wilayah **Surabaya** dan `MNF-GRS-01` khusus wilayah **Gresik**). Pemuatan paket dengan tujuan kota berbeda harus dicegah (`RouteMismatchException`), demikian pula akumulasi total muatan tidak boleh melampaui batas tonase kendaraan kurir (`OvercapacityException`).

4. **Persistensi Data Tanpa Database Server Eksternal (File I/O CSV):**
   Untuk kemudahan distribusi dan portabilitas aplikasi desktop mandiri, seluruh transaksi kargo dan riwayat pelacakan harus tersimpan persisten secara otomatis dalam berkas teks CSV (`data/shipments.csv`) menggunakan teknik *stream reader/writer* standar (`BufferedReader` dan `BufferedWriter`), serta mampu memulihkan objek secara utuh saat aplikasi dibuka kembali.

---

## 3. Metode Pengembangan & Arsitektur OOP

Pengembangan sistem Nusantara Cargo menerapkan metode **Project-Based Learning (PjBL)** secara inkremental, di mana setiap fitur bisnis dibangun berdasarkan pemahaman pilar-pilar Object-Oriented Programming (OOP) dari modul Pertemuan 1 hingga Pertemuan 15.

### Pemetaan 9 Pilar OOP terhadap Kode Sumber Proyek

| Pilar / Prinsip OOP | Deskripsi & Tujuan | Implementasi Nyata pada Kode Sumber |
| :--- | :--- | :--- |
| **1. Encapsulation & Defensive Validation** | Membatasi akses langsung ke data atribut (`private`) dan memasang validasi ketat pada setter/konstruktor agar *state* objek selalu valid. | Seluruh atribut di kelas `Customer`, `Courier`, `Shipment`, dan `DeliveryManifest`. Menolak berat $\le 0$, tarif $\le 0$, dan string kosong. |
| **2. Abstract Class** | Menjadi kelas induk tak berwujud instan yang mendefinisikan atribut umum dan mewajibkan kontrak method abstrak bagi subclass. | `public abstract class Shipment implements Trackable, Persistable, Reportable` mendefinisikan method abstrak `getChargeableWeight()`, `calculateTotalCost()`, dan `getShipmentType()`. |
| **3. Inheritance (Pewarisan)** | Menurunkan atribut dan perilaku dari kelas induk ke kelas anak guna menghindari duplikasi kode (*reusability*). | `RegularShipment`, `CargoVolumeShipment`, dan `ColdChainShipment` mewarisi `Shipment` via keyword `extends`. |
| **4. Polymorphism (Dynamic Dispatch)** | Kemampuan objek berbeda kelas anak untuk merespons pemanggilan method yang sama dengan perilaku spesifik masing-masing. | Pemanggilan `s.calculateTotalCost()` dan `s.getChargeableWeight()` otomatis mengeksekusi rumus reguler, volumetrik, atau rantai pendingin. |
| **5. Interfaces (Contract Standardization)** | Menstandarkan perilaku lintas hierarki tanpa keterikatan implementasi bawaan. | - `Trackable`: `addTrackingUpdate()` & `getTrackingHistory()`<br>- `Persistable`: `toCsvRow()`<br>- `Reportable`: `generateSummaryReport()` |
| **6. Method Overloading** | Mendefinisikan method bernama sama dalam satu kelas dengan daftar parameter yang berbeda. | `DeliveryManifest.addShipment(Shipment s)` (pemuatan standar) vs `DeliveryManifest.addShipment(Shipment s, boolean priorityFlag)` (pemuatan antrean terdepan index 0). |
| **7. Composition (Komposisi)** | Hubungan *has-a* yang bersifat terikat penuh di mana siklus hidup objek bagian bergantung mutlak pada objek induk. | `Shipment` memiliki `List<TrackingLog>`. Objek log dibuat dan dikelola di dalam `Shipment`. Jika `Shipment` dihapus, log-nya otomatis musnah. |
| **8. Aggregation (Agregasi)** | Hubungan *has-a* yang bersifat independen di mana objek anggota tetap eksis mandiri di luar objek pemilik. | `DeliveryManifest` memiliki `Courier` dan `List<Shipment>`. Saat kargo dikeluarkan (`removeShipment`), paket kargo tetap eksis di dalam `ShipmentRepository`. |
| **9. Custom Exception Handling** | Pembuatan kelas turunan `Exception` untuk menangani kondisi anomali bisnis spesifik secara terstruktur. | `InvalidShipmentException`, `OvercapacityException`, `RouteMismatchException`, dan `SpoilageRiskException`. |

---

## 4. Perancangan Sistem (UML Diagrams)

### 4.1 Use Case Diagram

```mermaid
flowchart LR
    subgraph Aktor
        Admin["Admin / Petugas Logistik"]
        Kurir["Kurir Armada Logistik"]
        Storage["Sistem Penyimpanan CSV"]
    end

    subgraph "Sistem Nusantara Cargo"
        UC1["Pendaftaran Kargo Baru (Regular/Volume/Cold-Chain)"]
        UC2["Validasi Aturan Bisnis Defensif"]
        UC3["Penyusunan Manifest Berbasis Wilayah (Zone Routing)"]
        UC4["Validasi Wilayah Rute (Route Mismatch Prevention)"]
        UC5["Validasi Kapasitas Muatan Armada (Overcapacity Prevention)"]
        UC6["Pengeluaran Kargo dari Manifest (Aggregation Unload)"]
        UC7["Pencatatan & Pelacakan Riwayat Status (Tracking Log)"]
        UC8["Rekapitulasi Laporan Omzet Harian & Bulanan"]
        UC9["Ekspor Laporan Audit ke File Teks (.txt)"]
        UC10["Persistensi Data Kargo ke CSV (Save & Load)"]
    end

    Admin --> UC1
    Admin --> UC3
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9
    Admin --> UC10

    Kurir --> UC7
    Kurir --> UC3

    UC1 -.->|"include"| UC2
    UC3 -.->|"include"| UC4
    UC3 -.->|"include"| UC5
    UC8 -.->|"extend"| UC9
    UC10 --> Storage
    UC9 --> Storage
```

*Deskripsi Use Case Diagram:*  
Admin bertindak sebagai pengguna utama yang melakukan registrasi paket, perakitan manifest, ekspor laporan, dan sinkronisasi file CSV. Kurir armada berinteraksi dengan sistem untuk melihat muatan kargo yang ditugaskan kepadanya serta memperbarui status pelacakan logistik.

---

### 4.2 Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    CUSTOMER {
        string customerId PK
        string name
        string phoneNumber
        string address
    }

    COURIER {
        string courierId PK
        string name
        string vehiclePlate
        double maxCapacityKg
    }

    DELIVERY_MANIFEST {
        string manifestId PK
        string courierId FK
        string targetRegion
        double totalChargeableWeight
        double totalManifestValue
    }

    SHIPMENT {
        string trackingNumber PK
        string customerId FK
        string receiverName
        string destinationCity
        double actualWeightKg
        double baseRatePerKg
        int transitHours
        date createdDate
        string shipmentType
    }

    REGULAR_SHIPMENT {
        string trackingNumber PK, FK
    }

    CARGO_VOLUME_SHIPMENT {
        string trackingNumber PK, FK
        double lengthCm
        double widthCm
        double heightCm
        double palletHandlingFee
        double volumetricWeight
    }

    COLD_CHAIN_SHIPMENT {
        string trackingNumber PK, FK
        double targetTempCelsius
        double coolingSurchargePerKg
    }

    TRACKING_LOG {
        string logId PK
        string trackingNumber FK
        datetime timestamp
        string location
        string description
    }

    CUSTOMER ||--o{ SHIPMENT : "melakukan pengiriman"
    SHIPMENT ||--|{ TRACKING_LOG : "memiliki riwayat (komposisi)"
    COURIER ||--o{ DELIVERY_MANIFEST : "ditugaskan mengantar"
    DELIVERY_MANIFEST }o--o{ SHIPMENT : "memuat paket (agregasi)"
    SHIPMENT ||--|| REGULAR_SHIPMENT : "subclass spesialisasi"
    SHIPMENT ||--|| CARGO_VOLUME_SHIPMENT : "subclass spesialisasi"
    SHIPMENT ||--|| COLD_CHAIN_SHIPMENT : "subclass spesialisasi"
```

*Deskripsi ERD:*  
Struktur entitas menunjukkan bahwa satu pelanggan dapat mengirim banyak paket kargo (`1 to N`). Setiap paket kargo memiliki banyak log riwayat transit (`1 to N`) secara komposisi. Hubungan antara `DELIVERY_MANIFEST` dan `SHIPMENT` bersifat relasi banyak-ke-banyak (*N to M*) secara agregasi, di mana paket dapat dimuat maupun dikeluarkan dari manifest tanpa menghapus entitas kargo aslinya.

---

### 4.3 Activity Diagram

#### A. Alur Pendaftaran Kargo & Validasi Defensif
```mermaid
flowchart TD
    Start([Mulai Registrasi Kargo]) --> InputData["Petugas mengisi form: Resi, Kota Tujuan, Pengirim, Penerima, Alamat Lengkap, Berat, Tarif, Transit"]
    InputData --> CheckEmpty{"Apakah ada field kosong atau nilai <= 0?"}
    
    CheckEmpty -- "Ya" --> ThrowInvalid["Lempar InvalidShipmentException\nTampilkan Alert Error"]
    ThrowInvalid --> InputData
    
    CheckEmpty -- "Tidak" --> SelectType{"Pilih Tipe Layanan Kargo"}
    
    SelectType -- "Regular Cargo" --> CreateRegular["Instansiasi RegularShipment\nChargeable Weight = Actual Weight"]
    
    SelectType -- "Cargo Volume" --> InputDimensi["Input Dimensi P x L x T & Biaya Pallet"]
    InputDimensi --> CheckDimensi{"Dimensi > 0 dan Pallet >= 0?"}
    CheckDimensi -- "Tidak" --> ThrowInvalid
    CheckDimensi -- "Ya" --> CreateVolume["Hitung Volumetric = PxLxT / 6000\nChargeable = Max(Actual, Volumetric)\nInstansiasi CargoVolumeShipment"]
    
    SelectType -- "Cold-Chain" --> InputCold["Input Suhu Target (-25 s/d 8 C) & Biaya Pendingin"]
    InputCold --> CheckTemp{"Suhu valid & Transit <= 24 Jam?"}
    CheckTemp -- "Transit > 24 Jam" --> ThrowSpoilage["Lempar SpoilageRiskException\nPeringatan Risiko Kerusakan Termal!"]
    ThrowSpoilage --> InputCold
    CheckTemp -- "Suhu di luar range" --> ThrowInvalid
    CheckTemp -- "Valid" --> CreateCold["Instansiasi ColdChainShipment\nBiaya = Berat x (Tarif + Surcharge)"]
    
    CreateRegular --> SaveRepo["Tambahkan ke ShipmentRepository (ArrayList)"]
    CreateVolume --> SaveRepo
    CreateCold --> SaveRepo
    
    SaveRepo --> CreateLog["Buat TrackingLog Awal: 'Resi Diterbitkan di Gudang Asal'"]
    CreateLog --> UpdateUI["Perbarui Tabel, Kartu KPI, & Set Status 'Belum Disimpan'"]
    UpdateUI --> End([Selesai])
```

#### B. Alur Pemuatan Kargo ke Manifest Kurir & Validasi Wilayah (Zone Routing)
```mermaid
flowchart TD
    StartLoad([Mulai Pemuatan Kargo ke Truk]) --> PickManifest["Pilih Lembar Manifest Kurir (Target Region & Kurir)"]
    PickManifest --> PickCargo["Pilih Paket Kargo dari Dropdown"]
    PickCargo --> CheckMatch{"Kota Tujuan Paket == Wilayah Target Manifest?\n(destinationCity.equalsIgnoreCase(targetRegion))"}
    
    CheckMatch -- "Tidak Sesuai" --> ThrowMismatch["Lempar RouteMismatchException!\nPaket ditolak untuk manifest rute ini"]
    ThrowMismatch --> EndLoadFail([Pemuatan Ditolak])
    
    CheckMatch -- "Sesuai" --> CheckCapacity{"(Beban Saat Ini + Beban Paket Baru) <= Kapasitas Maks Truk?"}
    
    CheckCapacity -- "Melebihi Kapasitas" --> ThrowOver["Lempar OvercapacityException!\nBeban melebihi kapasitas kendaraan kurir"]
    ThrowOver --> EndLoadFail
    
    CheckCapacity -- "Muatan Aman" --> CheckPriority{"Opsi Jalur Prioritas Aktif?"}
    
    CheckPriority -- "Ya" --> AddPriority["Sisipkan di index 0 manifest (Antrean Terdepan)\nCatat Log: Dimuat ke manifest prioritas"]
    CheckPriority -- "Tidak" --> AddNormal["Tambahkan di akhir manifest (Urutan Standar)\nCatat Log: Dimuat ke manifest pengiriman"]
    
    AddPriority --> UpdateManifestState["Perbarui Progress Bar Kapasitas Kurir & Daftar Muatan"]
    AddNormal --> UpdateManifestState
    UpdateManifestState --> EndLoadSuccess([Kargo Berhasil Dimuat])
```

---

### 4.4 Class Diagram Komprehensif (100% 1:1 Sinkron dengan Kode)

```mermaid
classDiagram
    direction TB

    class Persistable {
        <<interface>>
        +toCsvRow()* String
    }

    class Trackable {
        <<interface>>
        +addTrackingUpdate(location: String, status: String)* void
        +getTrackingHistory()* String
    }

    class Reportable {
        <<interface>>
        +generateSummaryReport()* String
    }

    class InvalidShipmentException {
        +InvalidShipmentException(message: String)
    }

    class OvercapacityException {
        -attemptedWeight: double
        -maxCapacity: double
        +OvercapacityException(message: String, attemptedWeight: double, maxCapacity: double)
        +getAttemptedWeight() double
        +getMaxCapacity() double
    }

    class RouteMismatchException {
        -destinationCity: String
        -targetRegion: String
        +RouteMismatchException(destinationCity: String, targetRegion: String)
        +RouteMismatchException(message: String)
        +getDestinationCity() String
        +getTargetRegion() String
    }

    class SpoilageRiskException {
        -transitHours: int
        -targetTempCelsius: double
        +SpoilageRiskException(message: String, transitHours: int, targetTempCelsius: double)
        +getTransitHours() int
        +getTargetTempCelsius() double
    }

    class Customer {
        -customerId: String
        -name: String
        -phoneNumber: String
        -address: String
        +Customer(customerId: String, name: String, phoneNumber: String, address: String)
        +getCustomerId() String
        +setCustomerId(customerId: String) void
        +getName() String
        +setName(name: String) void
        +getPhoneNumber() String
        +setPhoneNumber(phoneNumber: String) void
        +getAddress() String
        +setAddress(address: String) void
        +toJson() String
    }

    class Courier {
        -courierId: String
        -name: String
        -vehiclePlate: String
        -maxCapacityKg: double
        +Courier(courierId: String, name: String, vehiclePlate: String, maxCapacityKg: double)
        +getCourierId() String
        +setCourierId(courierId: String) void
        +getName() String
        +setName(name: String) void
        +getVehiclePlate() String
        +setVehiclePlate(vehiclePlate: String) void
        +getMaxCapacityKg() double
        +setMaxCapacityKg(maxCapacityKg: double) void
        +toJson() String
        +toString() String
    }

    class TrackingLog {
        -timestamp: LocalDateTime
        -location: String
        -description: String
        +TrackingLog(location: String, description: String)
        +TrackingLog(timestamp: LocalDateTime, location: String, description: String)
        +getTimestamp() LocalDateTime
        +getFormattedTimestamp() String
        +getLocation() String
        +getDescription() String
        +toLogSerialization() String
        +fromLogSerialization(raw: String)$ TrackingLog
        +toJson() String
        +toString() String
    }

    class Shipment {
        <<abstract>>
        -trackingNumber: String
        -sender: Customer
        -receiverName: String
        -destinationCity: String
        -actualWeightKg: double
        -baseRatePerKg: double
        -transitHours: int
        -createdDate: LocalDate
        -logs: List~TrackingLog~
        +Shipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int)
        +Shipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int, createdDate: LocalDate)
        +getChargeableWeight()* double
        +calculateTotalCost()* double
        +getShipmentType()* String
        +addExistingTrackingLog(log: TrackingLog) void
        +clearLogs() void
        +getTrackingHistory() String
        +getLogs() List~TrackingLog~
        +serializeLogs() String
        +generateSummaryReport() String
        +getTrackingNumber() String
        +setTrackingNumber(trackingNumber: String) void
        +getSender() Customer
        +setSender(sender: Customer) void
        +getReceiverName() String
        +setReceiverName(receiverName: String) void
        +getDestinationCity() String
        +setDestinationCity(destinationCity: String) void
        +getActualWeightKg() double
        +setActualWeightKg(actualWeightKg: double) void
        +getBaseRatePerKg() double
        +setBaseRatePerKg(baseRatePerKg: double) void
        +getTransitHours() int
        +setTransitHours(transitHours: int) void
        +getCreatedDate() LocalDate
        +setCreatedDate(createdDate: LocalDate) void
        +toJson() String
        #appendSpecificJsonFields(sb: StringBuilder)* void
        +toString() String
    }

    class RegularShipment {
        +RegularShipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int)
        +RegularShipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int, createdDate: LocalDate)
        +getChargeableWeight() double
        +calculateTotalCost() double
        +getShipmentType() String
        +toCsvRow() String
        #appendSpecificJsonFields(sb: StringBuilder) void
    }

    class CargoVolumeShipment {
        -lengthCm: double
        -widthCm: double
        -heightCm: double
        -palletHandlingFee: double
        +CargoVolumeShipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int, lengthCm: double, widthCm: double, heightCm: double)
        +CargoVolumeShipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int, lengthCm: double, widthCm: double, heightCm: double, palletHandlingFee: double)
        +CargoVolumeShipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int, lengthCm: double, widthCm: double, heightCm: double, palletHandlingFee: double, createdDate: LocalDate)
        +setDimensions(lengthCm: double, widthCm: double, heightCm: double) void
        +getLengthCm() double
        +getWidthCm() double
        +getHeightCm() double
        +getPalletHandlingFee() double
        +setPalletHandlingFee(palletHandlingFee: double) void
        +getVolumetricWeight() double
        +getChargeableWeight() double
        +calculateTotalCost() double
        +getShipmentType() String
        +toCsvRow() String
        #appendSpecificJsonFields(sb: StringBuilder) void
    }

    class ColdChainShipment {
        -targetTempCelsius: double
        -coolingSurchargePerKg: double
        +ColdChainShipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int, targetTempCelsius: double)
        +ColdChainShipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int, targetTempCelsius: double, coolingSurchargePerKg: double)
        +ColdChainShipment(trackingNumber: String, sender: Customer, receiverName: String, destinationCity: String, actualWeightKg: double, baseRatePerKg: double, transitHours: int, targetTempCelsius: double, coolingSurchargePerKg: double, createdDate: LocalDate)
        +getTargetTempCelsius() double
        +setTargetTempCelsius(targetTempCelsius: double) void
        +getCoolingSurchargePerKg() double
        +setCoolingSurchargePerKg(coolingSurchargePerKg: double) void
        +getChargeableWeight() double
        +calculateTotalCost() double
        +getShipmentType() String
        +toCsvRow() String
        #appendSpecificJsonFields(sb: StringBuilder) void
    }

    class DeliveryManifest {
        -manifestId: String
        -courier: Courier
        -targetRegion: String
        -shipments: List~Shipment~
        +DeliveryManifest(manifestId: String, courier: Courier, targetRegion: String)
        +DeliveryManifest(manifestId: String, courier: Courier)
        +getManifestId() String
        +setManifestId(manifestId: String) void
        +getCourier() Courier
        +setCourier(courier: Courier) void
        +getTargetRegion() String
        +setTargetRegion(targetRegion: String) void
        +getShipments() List~Shipment~
        +getTotalChargeableWeight() double
        +getTotalManifestValue() double
        +addShipment(s: Shipment) void
        +addShipment(s: Shipment, priorityFlag: boolean) void
        +removeShipment(trackingNumber: String) boolean
        +toJson() String
        +toString() String
    }

    class ShipmentRepository {
        -shipments: List~Shipment~
        -hasUnsavedChanges: boolean
        +ShipmentRepository()
        +hasUnsavedChanges() boolean
        +setHasUnsavedChanges(status: boolean) void
        +addShipment(shipment: Shipment) void
        +existsByTrackingNumber(trackingNumber: String) boolean
        +findByTrackingNumber(trackingNumber: String) Optional~Shipment~
        +getAllShipments() List~Shipment~
        +removeShipment(trackingNumber: String) boolean
        +clear() void
        +saveToFile(filePath: String) void
        +loadFromFile(filePath: String) int
        +getDailyReport(date: LocalDate) String
        +getMonthlyReport(month: YearMonth) String
        +exportReportToTxt(filePath: String, reportContent: String) void
        +initializeDefaultData() void
    }

    class ManifestRepository {
        -manifests: List~DeliveryManifest~
        -couriers: List~Courier~
        +ManifestRepository()
        -initializeDefaultCouriers() void
        +addCourier(courier: Courier) void
        +getAllCouriers() List~Courier~
        +findCourierById(courierId: String) Optional~Courier~
        +addManifest(manifest: DeliveryManifest) void
        +getAllManifests() List~DeliveryManifest~
        +findManifestById(manifestId: String) Optional~DeliveryManifest~
    }

    class CargoJavaFxApp {
        -shipmentRepo: ShipmentRepository
        -manifestRepo: ManifestRepository
        -observableShipments: ObservableList~Shipment~
        -observableManifests: ObservableList~DeliveryManifest~
        -observableCouriers: ObservableList~Courier~
        +init() void
        +start(primaryStage: Stage) void
        -createHeaderBar(stage: Stage) HBox
        -createKpiSummaryCards() HBox
        -createShipmentFormPanel() VBox
        -createManifestPanel() VBox
        -createTablePanel() VBox
        -handleRegisterShipment() void
        -handleAssignToManifest() void
        -handleCreateNewManifestDialog() void
        -handleOpenTrackingDialog() void
        -handleDeleteShipment() void
        -showReportDialog(owner: Stage) void
        -saveToCsv() void
        -loadFromCsv() void
    }

    class CargoConsoleUi {
        -shipmentRepo: ShipmentRepository
        -manifestRepo: ManifestRepository
        -scanner: Scanner
        +CargoConsoleUi()
        +start() void
    }

    class Main {
        +main(args: String[])$ void
    }

    class SystemVerificationTest {
        +main(args: String[])$ void
    }

    Trackable <|.. Shipment : implements
    Persistable <|.. Shipment : implements
    Reportable <|.. Shipment : implements

    Shipment <|-- RegularShipment : extends
    Shipment <|-- CargoVolumeShipment : extends
    Shipment <|-- ColdChainShipment : extends

    Shipment o-- Customer : Association (sender)
    Shipment *-- TrackingLog : Composition (exclusive logs)
    DeliveryManifest o-- Courier : Aggregation (courier)
    DeliveryManifest o-- Shipment : Aggregation (manifest items)

    ShipmentRepository o-- Shipment : manages
    ManifestRepository o-- DeliveryManifest : manages
    ManifestRepository o-- Courier : manages

    CargoJavaFxApp o-- ShipmentRepository : uses
    CargoJavaFxApp o-- ManifestRepository : uses
    CargoConsoleUi o-- ShipmentRepository : uses
    CargoConsoleUi o-- ManifestRepository : uses

    Main ..> CargoJavaFxApp : launches
    SystemVerificationTest ..> ShipmentRepository : verifies
    SystemVerificationTest ..> ManifestRepository : verifies

    DeliveryManifest ..> OvercapacityException : throws
    DeliveryManifest ..> RouteMismatchException : throws
    DeliveryManifest ..> InvalidShipmentException : throws
    ColdChainShipment ..> SpoilageRiskException : throws
    Shipment ..> InvalidShipmentException : throws
```

---

## 5. Hasil Demo & Pengujian Aplikasi

### 5.1 Demonstrasi 6 Kondisi Operasional (Tangkapan Layar Asli Aplikasi)

Berikut adalah dokumentasi visual hasil tangkapan layar asli beresolusi tinggi (1280x840) dari aplikasi JavaFX **Nusantara Cargo** yang sedang berjalan:

#### Tahap 1: Tampilan Awal Dashboard Utama Penuh
Saat aplikasi pertama kali dibuka, sistem langsung menginisialisasi 4 kartu KPI ringkasan, form pendaftaran kargo di sebelah kiri, lembar manifest kurir di sebelah kanan, dan tabel database pengiriman di bagian bawah.

![Tampilan Awal Dashboard Utama Penuh](docs/screenshots/01_dashboard_utama.png)  
*Gambar 5.1: Tampilan dashboard utama penuh dengan 4 kartu KPI, form registrasi, panel manifest Surabaya, dan tabel database kargo.*

---

#### Tahap 2: Pengujian Aturan Bisnis Rantai Pendingin (Cold-Chain Spoilage Risk)
Ketika petugas mencoba mendaftarkan pengiriman kargo berpendingin (*Cold-Chain*) dengan estimasi durasi transit **36 jam** (melebihi toleransi maksimal 24 jam), sistem secara defensif menolak instansiasi objek dan melempar eksepsi `SpoilageRiskException` yang ditampilkan melalui dialog modal popup error.

![Dialog Peringatan Cold-Chain Spoilage Risk](docs/screenshots/02_error_coldchain.png)  
*Gambar 5.2: Dialog pop-up Alert(ERROR) menangkap SpoilageRiskException saat waktu transit Cold-Chain bernilai 36 jam (> 24 jam).*

---

#### Tahap 3: Sukses Registrasi Kargo Baru & Indikator Status Memori
Setelah data paket valid didaftarkan (`NCG-SUB-77` tujuan Surabaya seberat 15.0 kg), paket baru langsung masuk ke dalam memori. Angka KPI Total Kargo bertambah menjadi 5 paket, tabel pengiriman menampilkan baris baru, dan indikator badge penyimpanan di header otomatis berubah menjadi kuning oranye bertuliskan **`Ada Perubahan Belum Disimpan`**.

![Sukses Registrasi Kargo Baru](docs/screenshots/03_sukses_input_kargo.png)  
*Gambar 5.3: Kargo baru berhasil terdaftar, KPI ter-update, dan badge status berubah menjadi kuning 'Ada Perubahan Belum Disimpan'.*

---

#### Tahap 4: Pengujian Validasi Wilayah Rute Manifest (Zone-Based Routing)
Ketika petugas memilih manifest `MNF-SUB-01` (khusus wilayah **Surabaya**) kemudian mencoba memuat kargo `[NCG-3003]` yang memiliki kota tujuan **Gresik**, sistem menolak pemuatan tersebut dan melempar eksepsi `RouteMismatchException` agar rute kurir tidak tercampur antar kota.

![Dialog Peringatan Route Mismatch Exception](docs/screenshots/04_error_wilayah_overload.png)  
*Gambar 5.4: Dialog pop-up Alert(ERROR) menangkap RouteMismatchException menolak penggabungan paket tujuan Gresik ke manifest Surabaya.*

---

#### Tahap 5: Pemuatan Kargo ke Manifest Sukses & Dialog Tracking Log (Komposisi)
Ketika kargo yang sesuai wilayah (`NCG-1001` tujuan Surabaya) dimuat ke manifest Surabaya, progress bar tonase kurir bertambah secara proporsional (warna hijau). Tombol merah *"Keluarkan"* tersedia untuk membuktikan relasi **Agregasi**. Ketika tombol *"Lihat / Update Tracking Log"* diklik, muncul dialog modal yang menampilkan riwayat pelacakan eksklusif hasil relasi **Komposisi**.

![Manifest Kurir Terisi dan Dialog Tracking Log](docs/screenshots/05_manifest_sukses_dan_tracking.png)  
*Gambar 5.5: Manifest kurir terisi muatan dengan progress bar kapasitas aktif serta dialog modal riwayat tracking log komposisi.*

---

#### Tahap 6: Persistensi Data ke File CSV & Pemulihan Status 'Saved'
Ketika tombol **"Simpan ke CSV"** ditekan, seluruh data pengiriman kargo dalam `ShipmentRepository` disimpan ke berkas `data/shipments.csv` menggunakan `BufferedWriter`. Status badge di header kembali berwarna hijau **`Tersimpan di CSV`**, dan dialog konfirmasi menampilkan ringkasan data yang tersimpan persisten.

![Status Tersimpan di CSV](docs/screenshots/06_simpan_csv.png)  
*Gambar 5.6: Notifikasi keberhasilan penyimpanan persisten CSV dan status badge kembali hijau 'Tersimpan di CSV'.*

---

### 5.2 Tabel 12 Skenario Pengujian Fungsional (Test Matrix)

Berikut adalah rekapitulasi pengujian fungsional sistem yang mencakup skenario pengujian normal (*positive testing*) dan pengujian kondisi ekstrem/anomali (*negative edge-case testing*):

| No | ID Uji | Fitur / Skenario Pengujian | Input / Kondisi | Ekspektasi Sistem | Hasil Aktual | Status |
| :---: | :---: | :--- | :--- | :--- | :--- | :---: |
| 1 | TC-01 | Registrasi Kargo Reguler | Resi: `NCG-1001`, Berat: 5 kg, Tarif: Rp 15.000 | Chargeable: 5 kg, Biaya: Rp 75.000 | Chargeable: 5.0 kg, Biaya: Rp 75.000 | **PASS** |
| 2 | TC-02 | Kalkulasi Kargo Volumetrik | Berat: 30 kg, Dimensi: $100 \times 80 \times 60$ cm | Volumetrik: 80 kg, Chargeable: 80 kg | Chargeable: 80.0 kg, Biaya: Rp 995.000 | **PASS** |
| 3 | TC-03 | Validasi Suhu Cold-Chain | Suhu: $-30.0^\circ\text{C}$ (di luar batas) | Melempar `InvalidShipmentException` | Alert: Suhu harus antara -25 s/d 8 °C | **PASS** |
| 4 | TC-04 | Proteksi Durasi Rantai Pendingin | Suhu: $4^\circ\text{C}$, Transit: 36 jam | Melempar `SpoilageRiskException` | Alert: Risiko pembusukan kargo termal | **PASS** |
| 5 | TC-05 | Validasi Enkapsulasi Input | Berat aktual $\le 0$ atau tarif $\le 0$ | Melempar `InvalidShipmentException` | Nilai ditolak, data memori aman | **PASS** |
| 6 | TC-06 | Pemuatan Sesuai Rute Wilayah | Paket: Surabaya $\rightarrow$ Manifest: Surabaya | Paket berhasil dimuat ke manifest | Paket masuk ke daftar muatan truk | **PASS** |
| 7 | TC-07 | Proteksi Rute Beda Wilayah | Paket: Gresik $\rightarrow$ Manifest: Surabaya | Melempar `RouteMismatchException` | Alert: Paket ditolak untuk manifest rute ini | **PASS** |
| 8 | TC-08 | Proteksi Tonase Truk Kurir | Total beban kargo melebihi kapasitas kurir | Melempar `OvercapacityException` | Alert: Muatan melebihi batas armada | **PASS** |
| 9 | TC-09 | Method Overloading Jalur Prioritas | Pemuatan dengan `priorityFlag = true` | Paket ditempatkan pada index 0 manifest | Paket menempati antrean pertama | **PASS** |
| 10 | TC-10 | Pembuktian Relasi Agregasi | Mengeluarkan kargo dari manifest kurir | Kargo terhapus dari manifest tapi ada di repo | Beban truk berkurang, paket di tabel tetap utuh | **PASS** |
| 11 | TC-11 | Pembuktian Komposisi Log | Membuka riwayat pelacakan kargo | Log pelacakan terikat eksklusif ke nomor resi | Riwayat log muncul lengkap sesuai resi | **PASS** |
| 12 | TC-12 | Persistensi File I/O CSV & TXT | Simpan ke CSV & Ekspor Rekap TXT | Berkas `shipments.csv` & `.txt` terisi valid | File tersimpan rapi via BufferedReader/Writer | **PASS** |

---

## 6. Kesimpulan & Saran Pengembangan

### 6.1 Kesimpulan
1. Sistem Manajemen Ekspedisi & Logistik Kargo (**Nusantara Cargo**) telah berhasil dibangun secara mandiri menggunakan **Java SE murni dan JavaFX 21** dengan menerapkan seluruh standar kurikulum mata kuliah Pemrograman Berorientasi Objek (PBO) dari Pertemuan 1 hingga Pertemuan 15.
2. Seluruh pilar OOP (Enkapsulasi, Abstraksi, Pewarisan, Polimorfisme dinamis, Kontrak Interface, Overloading, Komposisi, dan Agregasi) berhasil dibuktikan keberfungsiannya secara nyata pada logika bisnis operasional kargo.
3. Fitur inovasi spesifik industri seperti **Kalkulasi Volumetrik IATA**, **Proteksi Termal Cold-Chain**, dan **Zone-Based Manifest Routing** berhasil memitigasi 4 risiko operasional logistik utama di dunia nyata.
4. Pengujian otomatis menyeluruh membuktikan keandalan sistem dengan tingkat kelulusan **100% (10/10 automated suite & 12/12 functional scenario PASS)**.

### 6.2 Saran Pengembangan
1. **Integrasi Barcode / QR Code Scanner:** Menambahkan library pembacaan barcode resi untuk pemindaian instan saat kargo tiba di gudang transit.
2. **Konektivitas GPS Live Tracking:** Menghubungkan titik koordinat armada kurir ke API peta digital untuk visualisasi rute ekspedisi secara spasial.
3. **Multi-Role Authentication:** Menambahkan modul login berbasis peran (Role-Based Access Control) antara super admin, admin gudang, dan kurir lapangan.
