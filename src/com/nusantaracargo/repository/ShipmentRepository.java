package com.nusantaracargo.repository;

import com.nusantaracargo.exception.InvalidShipmentException;
import com.nusantaracargo.exception.SpoilageRiskException;
import com.nusantaracargo.model.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ShipmentRepository {
    private final List<Shipment> shipments;
    private boolean hasUnsavedChanges;

    public ShipmentRepository() {
        this.shipments = new ArrayList<>();
        this.hasUnsavedChanges = false;
    }

    public synchronized boolean hasUnsavedChanges() {
        return hasUnsavedChanges;
    }

    public synchronized void setHasUnsavedChanges(boolean status) {
        this.hasUnsavedChanges = status;
    }

    public synchronized void addShipment(Shipment shipment) throws InvalidShipmentException {
        if (shipment == null) {
            throw new InvalidShipmentException("Data pengiriman tidak boleh bernilai null.");
        }
        if (existsByTrackingNumber(shipment.getTrackingNumber())) {
            throw new InvalidShipmentException("Nomor resi '" + shipment.getTrackingNumber() + "' sudah terdaftar di sistem.");
        }
        shipments.add(shipment);
        this.hasUnsavedChanges = true;
    }

    public synchronized boolean existsByTrackingNumber(String trackingNumber) {
        if (trackingNumber == null) return false;
        return shipments.stream()
                .anyMatch(s -> s.getTrackingNumber().equalsIgnoreCase(trackingNumber.trim()));
    }

    public synchronized Optional<Shipment> findByTrackingNumber(String trackingNumber) {
        if (trackingNumber == null) return Optional.empty();
        return shipments.stream()
                .filter(s -> s.getTrackingNumber().equalsIgnoreCase(trackingNumber.trim()))
                .findFirst();
    }

    public synchronized List<Shipment> getAllShipments() {
        return Collections.unmodifiableList(new ArrayList<>(shipments));
    }

    public synchronized boolean removeShipment(String trackingNumber) {
        if (trackingNumber == null) return false;
        boolean removed = shipments.removeIf(s -> s.getTrackingNumber().equalsIgnoreCase(trackingNumber.trim()));
        if (removed) {
            this.hasUnsavedChanges = true;
        }
        return removed;
    }

    public synchronized void clear() {
        shipments.clear();
    }

    // Penyimpanan data ke file CSV dengan BufferedWriter
    public synchronized void saveToFile(String filePath) throws IOException {
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("#TYPE;TRACKING_NUM;CUST_ID;CUST_NAME;CUST_PHONE;CUST_ADDR;RECEIVER_NAME;DEST_CITY;ACTUAL_WEIGHT;BASE_RATE;TRANSIT_HOURS;PARAM1;PARAM2;PARAM3;PARAM4;LOGS;CREATED_DATE");
            writer.newLine();
            for (Shipment s : shipments) {
                writer.write(s.toCsvRow());
                writer.newLine();
            }
        }
        this.hasUnsavedChanges = false;
    }

    // Pembacaan data dari file CSV dengan BufferedReader
    public synchronized int loadFromFile(String filePath) throws IOException, InvalidShipmentException, SpoilageRiskException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("Berkas file data tidak ditemukan: " + filePath);
        }

        List<Shipment> loadedList = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue; // Lewati header atau baris kosong
                }

                String[] cols = line.split(";", -1);
                if (cols.length < 16) {
                    throw new InvalidShipmentException("Format CSV tidak valid pada baris " + lineNumber + ": kolom tidak lengkap.");
                }

                String type = cols[0].trim();
                String trackingNo = cols[1].trim();
                String custId = cols[2].trim();
                String custName = cols[3].trim();
                String custPhone = cols[4].trim();
                String custAddr = cols[5].trim();
                String receiver = cols[6].trim();
                String destCity = cols[7].trim();
                double actualWeight = Double.parseDouble(cols[8].trim());
                double baseRate = Double.parseDouble(cols[9].trim());
                int transitHours = Integer.parseInt(cols[10].trim());
                String p1 = cols[11].trim();
                String p2 = cols[12].trim();
                String p3 = cols[13].trim();
                String p4 = cols[14].trim();
                String rawLogs = cols[15].trim();

                LocalDate createdDate = LocalDate.now();
                if (cols.length >= 17 && !cols[16].trim().isEmpty() && !cols[16].trim().equals("-")) {
                    try {
                        createdDate = LocalDate.parse(cols[16].trim());
                    } catch (Exception ignored) {}
                }

                Customer sender = new Customer(custId, custName, custPhone, custAddr);
                Shipment shipment;

                switch (type.toUpperCase()) {
                    case "REGULAR":
                        shipment = new RegularShipment(trackingNo, sender, receiver, destCity, actualWeight, baseRate, transitHours, createdDate);
                        break;
                    case "CARGO_VOLUME":
                        double length = Double.parseDouble(p1);
                        double width = Double.parseDouble(p2);
                        double height = Double.parseDouble(p3);
                        double palletFee = Double.parseDouble(p4);
                        shipment = new CargoVolumeShipment(trackingNo, sender, receiver, destCity, actualWeight, baseRate, transitHours, length, width, height, palletFee, createdDate);
                        break;
                    case "COLD_CHAIN":
                        double temp = Double.parseDouble(p1);
                        double surcharge = Double.parseDouble(p2);
                        shipment = new ColdChainShipment(trackingNo, sender, receiver, destCity, actualWeight, baseRate, transitHours, temp, surcharge, createdDate);
                        break;
                    default:
                        throw new InvalidShipmentException("Tipe pengiriman tidak dikenal: " + type + " pada baris " + lineNumber);
                }

                // Pulihkan riwayat logs jika ada
                if (!rawLogs.equals("-") && !rawLogs.isEmpty()) {
                    shipment.clearLogs();
                    String[] logEntries = rawLogs.split("\\|");
                    for (String entry : logEntries) {
                        TrackingLog log = TrackingLog.fromLogSerialization(entry);
                        if (log != null) {
                            shipment.addExistingTrackingLog(log);
                        }
                    }
                }

                loadedList.add(shipment);
            }
        }

        // Terapkan seluruh data jika berhasil dimuat tanpa error
        this.shipments.clear();
        this.shipments.addAll(loadedList);
        this.hasUnsavedChanges = false;
        return loadedList.size();
    }

    // ============================================================
    // REKAP LAPORAN HARIAN & BULANAN (OMZET DAN VOLUME KARGO)
    // ============================================================
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID"));
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("id", "ID"));

    public synchronized String getDailyReport(LocalDate date) {
        if (date == null) date = LocalDate.now();
        List<Shipment> matching = new ArrayList<>();
        double totalActualWeight = 0;
        double totalChargeableWeight = 0;
        double totalOmzet = 0;

        int regCount = 0;
        int volCount = 0;
        int coldCount = 0;

        for (Shipment s : shipments) {
            if (s.getCreatedDate().equals(date)) {
                matching.add(s);
                totalActualWeight += s.getActualWeightKg();
                totalChargeableWeight += s.getChargeableWeight();
                totalOmzet += s.calculateTotalCost();

                if ("REGULAR".equalsIgnoreCase(s.getShipmentType())) regCount++;
                else if ("CARGO_VOLUME".equalsIgnoreCase(s.getShipmentType())) volCount++;
                else if ("COLD_CHAIN".equalsIgnoreCase(s.getShipmentType())) coldCount++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================================\n");
        sb.append("            LAPORAN REKAP HARIAN EKSPEDISI & LOGISTIK NUSANTARA CARGO                   \n");
        sb.append("                     Tanggal: ").append(date.format(DATE_FMT)).append("\n");
        sb.append("========================================================================================\n\n");
        sb.append("1. RINGKASAN EKSEKUTIF:\n");
        sb.append("   - Total Pengiriman       : ").append(matching.size()).append(" Kargo\n");
        sb.append("   - Total Berat Fisik      : ").append(String.format("%.2f kg\n", totalActualWeight));
        sb.append("   - Total Beban Tertagih   : ").append(String.format("%.2f kg\n", totalChargeableWeight));
        sb.append("   - Total Omzet Logistik   : ").append(CURRENCY.format(totalOmzet)).append("\n\n");

        sb.append("2. DISTRIBUSI LAYANAN KARGO:\n");
        sb.append("   - Regular Cargo          : ").append(regCount).append(" kargo\n");
        sb.append("   - Cargo Volume (Dimensi) : ").append(volCount).append(" kargo\n");
        sb.append("   - Cold-Chain (Pendingin) : ").append(coldCount).append(" kargo\n\n");

        sb.append("3. RINCIAN DAFTAR TRANSAKSI KARGO (Reportable):\n");
        sb.append("----------------------------------------------------------------------------------------\n");
        if (matching.isEmpty()) {
            sb.append("   (Tidak ada transaksi kargo yang terdaftar pada tanggal ini)\n");
        } else {
            for (int i = 0; i < matching.size(); i++) {
                sb.append(String.format("%2d. %s\n", i + 1, matching.get(i).generateSummaryReport()));
            }
        }
        sb.append("========================================================================================\n");
        sb.append("Dicetak otomatis oleh Sistem Manajemen Logistik Nusantara Cargo\n");
        return sb.toString();
    }

    public synchronized String getMonthlyReport(YearMonth month) {
        if (month == null) month = YearMonth.now();
        List<Shipment> matching = new ArrayList<>();
        double totalActualWeight = 0;
        double totalChargeableWeight = 0;
        double totalOmzet = 0;

        int regCount = 0;
        int volCount = 0;
        int coldCount = 0;

        for (Shipment s : shipments) {
            if (YearMonth.from(s.getCreatedDate()).equals(month)) {
                matching.add(s);
                totalActualWeight += s.getActualWeightKg();
                totalChargeableWeight += s.getChargeableWeight();
                totalOmzet += s.calculateTotalCost();

                if ("REGULAR".equalsIgnoreCase(s.getShipmentType())) regCount++;
                else if ("CARGO_VOLUME".equalsIgnoreCase(s.getShipmentType())) volCount++;
                else if ("COLD_CHAIN".equalsIgnoreCase(s.getShipmentType())) coldCount++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================================\n");
        sb.append("            LAPORAN REKAP BULANAN OMZET & VOLUME NUSANTARA CARGO                        \n");
        sb.append("                     Periode: ").append(month.format(MONTH_FMT)).append("\n");
        sb.append("========================================================================================\n\n");
        sb.append("1. RINGKASAN OMZET & VOLUME BULANAN:\n");
        sb.append("   - Total Akumulasi Kargo  : ").append(matching.size()).append(" Transaksi\n");
        sb.append("   - Total Berat Fisik      : ").append(String.format("%.2f kg\n", totalActualWeight));
        sb.append("   - Total Beban Tertagih   : ").append(String.format("%.2f kg\n", totalChargeableWeight));
        sb.append("   - Total Omzet Penjualan  : ").append(CURRENCY.format(totalOmzet)).append("\n");
        sb.append("   - Rata-rata Omzet / Hari : ").append(CURRENCY.format(totalOmzet / month.lengthOfMonth())).append("\n\n");

        sb.append("2. KOMPOSISI TIPE LAYANAN:\n");
        sb.append("   - Regular Cargo          : ").append(regCount).append(" kargo\n");
        sb.append("   - Cargo Volume           : ").append(volCount).append(" kargo\n");
        sb.append("   - Cold-Chain Termal      : ").append(coldCount).append(" kargo\n\n");

        sb.append("3. DAFTAR KARGO BULAN INI (Reportable):\n");
        sb.append("----------------------------------------------------------------------------------------\n");
        if (matching.isEmpty()) {
            sb.append("   (Tidak ada aktivitas pengiriman pada periode bulan ini)\n");
        } else {
            for (int i = 0; i < matching.size(); i++) {
                sb.append(String.format("%2d. %s\n", i + 1, matching.get(i).generateSummaryReport()));
            }
        }
        sb.append("========================================================================================\n");
        sb.append("Dicetak otomatis oleh Sistem Manajemen Logistik Nusantara Cargo\n");
        return sb.toString();
    }

    public synchronized void exportReportToTxt(String filePath, String reportContent) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Path berkas tujuan ekspor laporan tidak boleh kosong.");
        }
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(reportContent);
        }
    }

    // Inisialisasi data contoh awal (Dummy Data) jika file belum pernah dibuat
    public synchronized void initializeDefaultData() {
        try {
            Customer c1 = new Customer("CUST-001", "Budi Santoso", "081234567890", "Jl. Basuki Rahmat No. 12, Surabaya");
            Customer c2 = new Customer("CUST-002", "PT Citra Elektronik", "081987654321", "Kawasan Industri SIER, Surabaya");
            Customer c3 = new Customer("CUST-003", "Bio Farma Medika", "082155667788", "Jl. Diponegoro No. 45, Malang");
            Customer c4 = new Customer("CUST-004", "UD Mebel Nusantara", "085611223344", "Jl. Pahlawan No. 88, Semarang");

            // 1. Regular Shipment (Tujuan: Surabaya)
            Shipment s1 = new RegularShipment("NCG-1001", c1, "Ahmad Fauzi", "Surabaya", 5.0, 15000.0, 8);
            s1.addTrackingUpdate("Hub Logistik Surabaya", "Paket tiba di sorting hub Surabaya Pusat");
            s1.addTrackingUpdate("Sortir Pool Surabaya", "Paket siap dimuat ke armada kurir wilayah Surabaya");

            // 2. Cargo Volume Shipment (Tujuan: Surabaya)
            // Dimensi 100 x 80 x 60 cm = 480,000 / 6,000 = 80.0 kg vs Berat fisik 30.0 kg -> Chargeable: 80.0 kg
            Shipment s2 = new CargoVolumeShipment("NCG-2002", c2, "Toko Sinar Jaya", "Surabaya", 30.0, 12000.0, 12, 100.0, 80.0, 60.0, 35000.0);
            s2.addTrackingUpdate("Terminal Kargo Tanjung Perak", "Pallet kayu dipasang dan kontainer disegel");

            // 3. Cold Chain Shipment (Tujuan: Gresik)
            Shipment s3 = new ColdChainShipment("NCG-3003", c3, "RS Petrokimia Gresik", "Gresik", 12.0, 25000.0, 6, 4.0, 6000.0);
            s3.addTrackingUpdate("Cooling Facility Surabaya", "Suhu kontainer termo stabil pada 4.0 C");
            s3.addTrackingUpdate("Hub Gresik", "Transit pendingin aktif, siap antar ke RS Petrokimia");

            // 4. Cargo Volume Shipment (Tujuan: Gresik)
            // Dimensi 40 x 30 x 20 cm = 24,000 / 6,000 = 4.0 kg vs Berat fisik 25.0 kg -> Chargeable: 25.0 kg
            Shipment s4 = new CargoVolumeShipment("NCG-2004", c4, "UD Semen & Bangunan", "Gresik", 25.0, 14000.0, 8, 40.0, 30.0, 20.0, 25000.0);
            s4.addTrackingUpdate("Sortir Pool Surabaya", "Kargo bahan industri diterima dalam kondisi aman");

            shipments.add(s1);
            shipments.add(s2);
            shipments.add(s3);
            shipments.add(s4);
        } catch (Exception e) {
            System.err.println("Gagal menginisialisasi dummy data: " + e.getMessage());
        }
    }
}
