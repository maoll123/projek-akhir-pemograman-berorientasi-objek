# SISTEM MANAJEMEN EKSPEDISI & LOGISTIK KARGO (NUSANTARA CARGO)
**Aplikasi Desktop GUI Menggunakan JavaFX Modern & Arsitektur Object-Oriented Programming (OOP)**  
*Proyek Akhir Praktikum Pemrograman Berorientasi Objek (PBO) - PENS PSDKU Sumenep*

---

## 1. Deskripsi Proyek
**Nusantara Cargo** adalah aplikasi desktop GUI logistik kargo dan rantai pendingin (*cold-chain*) terintegrasi yang dibangun menggunakan **JavaFX 21** pada Java SE (JDK 17/21/25). Aplikasi ini menerapkan seluruh pilar dan prinsip Object-Oriented Programming (OOP) dari modul praktikum **Pertemuan 1 (P1) hingga Pertemuan 15 (P15)**.

Logika bisnis domain, persistensi file, antarmuka grafis, dan penanganan kesalahan terisolasi secara bersih (*Separation of Concerns*). Seluruh berkas dependensi JavaFX SDK (versi Windows x64) telah terbundel langsung di dalam folder proyek sehingga aplikasi dapat dijalankan secara instan **tanpa perlu instalasi Maven atau konfigurasi environment rumit**.

---

## 2. Struktur Direktori Proyek

```
projek akhir/
│
├── run.bat                                    # Script 1-klik untuk kompilasi & eksekusi instan di Windows
├── pom.xml                                    # Konfigurasi Maven (opsional untuk mvn javafx:run)
├── data/
│   └── shipments.csv                          # Berkas penyimpanan persisten (format CSV semicolon)
│
├── javafx-sdk/                                # SDK JavaFX 21.0.6 (Windows x64) terbundel
│   ├── bin/                                   # Native DLLs (glass.dll, prism_d3d.dll, dll.)
│   └── lib/                                   # JARs (javafx.controls.jar, javafx.fxml.jar, dll.)
│
├── out/                                       # Direktori output hasil kompilasi bytecode (.class)
├── LAPORAN_PROYEK.md                          # Laporan lengkap proyek PBO & dokumentasi UML
│
├── src/
│   └── com/
│       └── nusantaracargo/
│           ├── Main.java                      # Launcher entry point aplikasi JavaFX
│           ├── SystemVerificationTest.java    # Automated Test Suite (10/10 skenario uji lolos)
│           │
│           ├── contract/                      # [Interfaces - Modul P7]
│           │   ├── Persistable.java           # Contract serialisasi baris CSV
│           │   ├── Reportable.java            # Contract ringkasan rekapitulasi audit laporan
│           │   └── Trackable.java             # Contract audit riwayat pelacakan kargo
│           │
│           ├── exception/                     # [Custom Exceptions - Modul P10]
│           │   ├── InvalidShipmentException.java
│           │   ├── OvercapacityException.java
│           │   ├── RouteMismatchException.java # Exception rute paket tidak sesuai wilayah manifest
│           │   └── SpoilageRiskException.java
│           │
│           ├── model/                         # [Pilar OOP - Modul P1-P6, P9]
│           │   ├── Customer.java              # Aktor Pengirim
│           │   ├── Courier.java               # Armada Kurir Pengantar
│           │   ├── TrackingLog.java           # Log Pelacakan Eksklusif (Composition)
│           │   ├── Shipment.java              # Abstract Base Class Kargo
│           │   ├── RegularShipment.java       # Subclass: Kargo Tarif Reguler
│           │   ├── CargoVolumeShipment.java   # Subclass: Kargo Volumetrik (PxLxT / 6000)
│           │   ├── ColdChainShipment.java     # Subclass: Kargo Pendingin (-25 s/d 8 °C, max 24 jam)
│           │   └── DeliveryManifest.java      # Manifest Kurir (Aggregation & Overloading)
│           │
│           ├── repository/                    # [Collection & Persistence - Modul P11-P12]
│           │   ├── ManifestRepository.java    # ArrayList<DeliveryManifest> & Couriers
│           │   └── ShipmentRepository.java    # ArrayList<Shipment>, CRUD, & File I/O
│           │
│           └── ui/                            # [Desktop GUI Layer - Modul P13]
│               ├── CargoJavaFxApp.java        # Kelas Utama JavaFX Application
│               └── style.css                  # Tema visual modern emerald & slate
│
└── README.md                                  # Dokumentasi lengkap proyek
```

---

## 3. Diagram Arsitektur & Perancangan UML

### 3.1 Use Case Diagram
Diagram use case memodelkan interaksi antara **Admin / Petugas Logistik**, **Kurir Armada**, dan **Storage CSV** dengan use case fungsional sistem.

```mermaid
flowchart LR
    subgraph Aktor
        Admin["Admin / Petugas Logistik"]
        Kurir["Kurir Armada Logistik"]
        Storage["Sistem Penyimpanan Berkas"]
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

---

### 3.2 Entity-Relationship Diagram (ERD)
Diagram relasi entitas berikut memetakan struktur data logis, atribut, kunci utama (*Primary Key*), kunci tamu (*Foreign Key*), serta kardinalitas relasi antar entitas bisnis.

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

---

### 3.3 Activity Diagram

#### A. Alur Pendaftaran Kargo & Validasi Defensif
```mermaid
flowchart TD
    Start([Mulai Registrasi Kargo]) --> InputData["Petugas mengisi form kargo: Resi, Kota Tujuan, Pengirim, Penerima, Alamat, Berat, Tarif, Transit"]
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

#### C. Alur Pengeluaran Kargo dari Manifest Kurir (Prinsip Aggregation)
```mermaid
flowchart TD
    StartUnload([Pengeluaran Kargo]) --> ClickRemove["Klik tombol 'Keluarkan' pada baris kargo di manifest"]
    ClickRemove --> CallRemove["Panggil method DeliveryManifest.removeShipment(trackingNumber)"]
    CallRemove --> UnlinkCargo["Hapus referensi kargo dari List di dalam manifest"]
    UnlinkCargo --> AppendLog["Tambahkan TrackingLog: 'Kargo dikeluarkan dari manifest'"]
    AppendLog --> RetainRepo["Objek kargo TETAP ADA di ShipmentRepository (Database Utuh)"]
    RetainRepo --> RefreshView["Perbarui kapasitas armada kurir & refresh tampilan manifest"]
    RefreshView --> EndUnload([Selesai])
```

#### D. Alur Rekapitulasi Laporan Harian & Bulanan serta Ekspor TXT
```mermaid
flowchart TD
    StartReport([Buka Dialog Laporan]) --> SelectPeriod{"Pilih Mode Periode"}
    SelectPeriod -- "Harian" --> PickDate["Pilih Tanggal via DatePicker"]
    SelectPeriod -- "Bulanan" --> PickMonth["Pilih Bulan & Tahun via DatePicker"]
    
    PickDate --> FilterDaily["Filter ArrayList berdasarkan createdDate == Tanggal Terpilih"]
    PickMonth --> FilterMonthly["Filter ArrayList berdasarkan YearMonth.from(createdDate) == Bulan Terpilih"]
    
    FilterDaily --> CalcMetrics["Hitung Total Kargo, Berat Fisik, Beban Tertagih, & Omzet"]
    FilterMonthly --> CalcMetrics
    
    CalcMetrics --> CallSummary["Panggil s.generateSummaryReport() secara polimorfik untuk tiap kargo"]
    CallSummary --> DisplayPreview["Tampilkan teks laporan terformat pada TextArea Monospace"]
    
    DisplayPreview --> WantExport{"Petugas Mengklik 'Export Laporan (.txt)'?"}
    WantExport -- "Tidak" --> CloseReport([Tutup Dialog])
    WantExport -- "Ya" --> FileDialog["Buka FileChooser dialog untuk memilih lokasi simpan"]
    FileDialog --> WriteFile["Tulis teks laporan via BufferedWriter & FileWriter"]
    WriteFile --> ExportSuccess["Tampilkan Alert 'Export Berhasil'"]
    ExportSuccess --> CloseReport
```

---

### 3.4 Class Diagram Komprehensif (100% 1:1 Sinkron dengan Kode)
```mermaid
classDiagram
    direction TB

    %% INTERFACES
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

    %% CUSTOM EXCEPTIONS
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

    %% MODELS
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

    %% REPOSITORIES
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

    %% PRESENTATION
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

    %% RELATIONSHIPS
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

## 4. Fitur Antarmuka Desktop JavaFX

1. **Top Header & Bar Status Persistensi**:
   - Indikator status berkas: **"Tersimpan di CSV"** (badge hijau) vs **"Ada Perubahan Belum Disimpan"** (badge oranye).
   - Tombol **"Laporan Omzet & Volume"**: Membuka dialog rekapitulasi data harian/bulanan lengkap dengan opsi `DatePicker`, kalkulasi otomatis total transaksi, volume tertagih, dan omzet, serta tombol **"Export Laporan (.txt)"**.
   - Tombol cepat **"Simpan ke CSV"** dan **"Muat Ulang CSV"**.
   - Handler penutupan jendela (`stage.setOnCloseRequest`): memunculkan dialog konfirmasi `Alert(AlertType.CONFIRMATION)` jika ada perubahan memori yang belum disimpan sebelum jendela ditutup.
2. **Kartu Ringkasan KPI Real-Time**:
   - Total Kargo Aktif, Beban Tertagih (kg), Estimasi Omzet (Rp), dan Armada Kurir Terdaftar.
   - Nilai diperbarui otomatis secara reaktif saat ada data yang ditambah, dihapus, atau dimuat.
3. **Panel Kiri — Pendaftaran Kargo Baru (Dinamis & Defensif)**:
   - Pilihan tipe kargo via ComboBox: `Regular Cargo`, `Cargo Volume`, atau `Cold-Chain`.
   - Input **Kota Tujuan** menggunakan `ComboBox<String>` editable dengan opsi wilayah utama (`Surabaya`, `Gresik`, `Sidoarjo`, `Malang`, `Jakarta`, `Denpasar`) atau input kota kustom.
   - Field **Nama Penerima** dan **Alamat Lengkap Penerima** (contoh: `Jl. Ahmad Yani No. 45, Surabaya`) untuk memastikan kurir memiliki alamat tujuan spesifik saat mengantar paket.
   - Form dinamis: kolom dimensi $P \times L \times T$ (cm) dan biaya handling pallet hanya muncul saat memilih *Cargo Volume*; kolom suhu target (-25 s/d 8 °C) dan surcharge pendingin hanya muncul saat memilih *Cold-Chain*.
   - **Kalkulasi Live**: menampilkan beban tertagih (*chargeable weight*) dan estimasi biaya secara instan saat mengetik.
   - Menangkap `SpoilageRiskException` (bila estimasi transit Cold-Chain $> 24$ jam) dan `InvalidShipmentException` via dialog pop-up `Alert(AlertType.ERROR)` tanpa *crash*.
4. **Panel Kanan — Manifest Kurir, Rute Wilayah, & Uji Muatan (Zone-Based Routing & Overcapacity)**:
   - Memilih lembar manifest kurir per wilayah operasional (misal: `MNF-SUB-01 [Surabaya]` dan `MNF-GRS-01 [Gresik]`).
   - Badge informasi wilayah mencolok: **`WILAYAH RUTE: SURABAYA`** (biru) atau **`WILAYAH RUTE: GRESIK`** (hijau emerald).
   - Dropdown muat kargo menampilkan info kota tujuan dengan jelas (contoh: `[NCG-1001] Surabaya - 5.0 kg`).
   - **Validasi Rute Wilayah (`RouteMismatchException`)**: menolak paket jika kota tujuan tidak sesuai dengan wilayah rute manifest (contoh: paket Gresik ditolak saat dimasukkan ke manifest Surabaya).
   - **Progress Bar Kapasitas**: visualisasi beban terisi (hijau $< 70\%$, kuning $70-90\%$, merah $\ge 90\%$).
   - CheckBox *"Jalur Prioritas Pengantaran"* (menguji *Method Overloading*).
   - Menangkap `OvercapacityException` via dialog pop-up jika akumulasi muatan melebihi kapasitas kendaraan.
   - Tombol merah **"Keluarkan"** untuk membatalkan muatan kargo tanpa menghapusnya dari database pengiriman (membuktikan prinsip **Aggregation**).
5. **Panel Bawah — TableView, Filter Wilayah & Pelacakan**:
   - Filter dropdown wilayah (`Semua Wilayah`, `Surabaya`, `Gresik`, `Sidoarjo`, dll.) untuk memisahkan dan memonitor paket per area operasional secara eksklusif.
   - Kolom pencarian instan yang memfilter tabel secara *real-time*.
   - Tabel menampilkan daftar pengiriman kargo lengkap dengan kolom `No. Resi`, `Layanan`, `Pengirim -> Tujuan`, `Berat Fisik`, `Berat Tertagih`, `Total Biaya`, dan `Status Terakhir`.
   - Tombol **"Lihat / Update Tracking Log"** membuka jendela dialog pelacakan (*Trackable & Composition*) dan menyediakan form penambahan lokasi transit baru.
   - Tombol **"Hapus Kargo"** untuk menghapus resi dari sistem.

---

## 5. Cara Menjalankan Aplikasi (Siap Demo)

### Cara 1: Menggunakan Script Otomatis `run.bat` (Paling Direkomendasikan di Windows)
Cukup klik ganda berkas **`run.bat`** di File Explorer, atau jalankan melalui PowerShell / CMD:
```cmd
run.bat
```
Script ini akan:
1. Memeriksa keberadaan JavaFX SDK terbundel di `javafx-sdk\lib`.
2. Mengompilasi source code secara otomatis jika folder `out` belum ada.
3. Menyalin berkas styling `style.css`.
4. Menjalankan aplikasi JavaFX langsung ke layar tanpa error `JavaFX runtime components are missing`.

---

### Cara 2: Perintah Manual Melalui Terminal (PowerShell / CMD)
Jika ingin mengompilasi dan mengeksekusi secara manual:

**1. Kompilasi Source Code:**
```powershell
javac --module-path javafx-sdk\lib --add-modules javafx.controls,javafx.fxml -d out (Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName)
Copy-Item "src\com\nusantaracargo\ui\style.css" -Destination "out\com\nusantaracargo\ui\style.css" -Force
```

**2. Jalankan Aplikasi JavaFX:**
```powershell
java --module-path javafx-sdk\lib --add-modules javafx.controls,javafx.fxml -cp out com.nusantaracargo.Main
```

**3. Jalankan Automated Test Suite (Uji Logika Bisnis):**
```powershell
java -ea -cp out com.nusantaracargo.SystemVerificationTest
```

---

### Cara 3: Menggunakan Maven (Jika Maven Terpasang di PC)
Jika di laptop Anda telah terpasang Apache Maven (`mvn -v`):
```bash
mvn javafx:run
```

---

## 6. Catatan Jika Dipindahkan ke Komputer / Laptop Lain
- **Komputer Windows Lain:** Anda cukup meng-copy seluruh folder proyek ini ke flashdisk/drive lain. Karena folder `javafx-sdk` sudah disertakan, aplikasi langsung bisa dijalankan dengan mengklik `run.bat` asalkan laptop tujuan sudah memiliki Java (JDK 17 atau yang lebih baru).
- **Laptop macOS / Linux:** Karena native library JavaFX (DLL) di dalam `javafx-sdk` adalah versi Windows x64, pada macOS/Linux cukup gunakan Maven dengan perintah `mvn javafx:run`, atau unduh JavaFX SDK versi Mac/Linux dari [GluonHQ](https://gluonhq.com/products/javafx/).

---

## 7. Tabel 10 Skenario Pengujian Fungsional (Modul P14)

| No | Skenario Pengujian | Kategori Uji | Aksi / Input Pengujian | Hasil yang Diharapkan | Status |
|:--:| :--- | :---: | :--- | :--- | :---: |
| **TC-01** | Buka Aplikasi Desktop GUI | Positif | Eksekusi `run.bat` | Jendela JavaFX terbuka, KPI card dan tabel memuat 4 data kargo dari CSV. | **PASS** |
| **TC-02** | Input Kargo Reguler Berhasil | Positif | Resi `NCG-5001`, berat 6 kg, tarif Rp 15.000, transit 10 jam. | Kargo muncul di tabel, biaya Rp 90.000, badge berubah jadi `Ada Perubahan Belum Disimpan`. | **PASS** |
| **TC-03** | Kalkulasi Kargo Volumetrik Besar | Positif | Dimensi $100 \times 80 \times 60$ cm (80 kg), fisik 30 kg, tarif Rp 12.000, pallet Rp 25.000. | Berat tertagih diambil nilai tertinggi (80 kg), biaya Rp 985.000. | **PASS** |
| **TC-04** | Validasi Input Berat Non-Positif | Negatif | Input kargo dengan berat `-5.0` kg atau `0` kg. | Muncul dialog popup `Alert(ERROR)` menjelaskan berat harus $> 0$, data tidak masuk. | **PASS** |
| **TC-05** | Validasi Nomor Resi Duplikat | Negatif | Mendaftarkan kargo dengan resi yang telah ada (`NCG-2002`). | Muncul popup `Alert(ERROR)` bahwa resi telah terdaftar di sistem. | **PASS** |
| **TC-06** | Pengiriman Cold-Chain Normal | Positif | Suhu $4.0^\circ\text{C}$, transit 12 jam ($\le 24$ jam). | Kargo terdaftar normal dengan surcharge pendingin. | **PASS** |
| **TC-07** | Pelanggaran Batas Transit Cold-Chain | Negatif | Cold-Chain dengan transit 30 jam ($> 24$ jam batas toleransi). | Muncul popup `SpoilageRiskException`, transaksi dibatalkan demi mutu obat/makanan. | **PASS** |
| **TC-08** | Muat Kargo ke Manifest Kurir | Positif | Assign kargo 5 kg ke armada Blind Van Joko Susilo (75 kg). | Kargo masuk ke manifest, progress bar bertambah menjadi 5.0/75.0 kg (7%). | **PASS** |
| **TC-09** | Uji Kapasitas Lebih (*Overcapacity*) | Negatif | Assign kargo 80 kg ke kurir yang sisa kapasitasnya hanya 70 kg. | Muncul popup `OvercapacityException`, kargo ditolak dan tidak dimuat. | **PASS** |
| **TC-10** | Keluarkan Kargo dari Manifest | Positif | Klik tombol merah "Keluarkan" pada kargo di manifest. | Kargo terhapus dari manifest dan progress bar berkurang, namun kargo tetap ada di tabel utama (Aggregation). | **PASS** |
