package com.nusantaracargo.ui;

import com.nusantaracargo.exception.InvalidShipmentException;
import com.nusantaracargo.exception.OvercapacityException;
import com.nusantaracargo.exception.RouteMismatchException;
import com.nusantaracargo.exception.SpoilageRiskException;
import com.nusantaracargo.model.*;
import com.nusantaracargo.repository.ManifestRepository;
import com.nusantaracargo.repository.ShipmentRepository;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class CargoConsoleUi {
    private static final String DEFAULT_CSV_PATH = "data/shipments.csv";
    
    private final ShipmentRepository shipmentRepo;
    private final ManifestRepository manifestRepo;
    private final Scanner scanner;
    private boolean hasUnsavedChanges;

    public CargoConsoleUi(ShipmentRepository shipmentRepo, ManifestRepository manifestRepo) {
        this.shipmentRepo = shipmentRepo;
        this.manifestRepo = manifestRepo;
        this.scanner = new Scanner(System.in);
        this.hasUnsavedChanges = false;
        
        // Cek apakah data/shipments.csv sudah ada. Jika ada, muat secara otomatis; jika belum, muat dummy data.
        File csvFile = new File(DEFAULT_CSV_PATH);
        if (csvFile.exists()) {
            try {
                int count = shipmentRepo.loadFromFile(DEFAULT_CSV_PATH);
                System.out.println("[INFO] Berhasil memuat " + count + " data kargo dari " + DEFAULT_CSV_PATH);
            } catch (Exception e) {
                System.out.println("[WARNING] Gagal memuat berkas tersimpan (" + e.getMessage() + "). Menginisialisasi data standar.");
                shipmentRepo.initializeDefaultData();
                this.hasUnsavedChanges = true;
            }
        } else {
            shipmentRepo.initializeDefaultData();
            this.hasUnsavedChanges = true;
            System.out.println("[INFO] Berkas database awal belum ditemukan. Berhasil menginisialisasi 4 data simulasi awal.");
        }
    }

    public void start() {
        boolean running = true;
        while (running) {
            printHeader();
            printMainMenu();
            int choice = readInt("Pilih Menu [1 - 8]: ");
            System.out.println();

            switch (choice) {
                case 1:
                    handleCreateShipment();
                    break;
                case 2:
                    handleViewAllShipments();
                    break;
                case 3:
                    handleSearchAndUpdateTracking();
                    break;
                case 4:
                    handleManageManifest();
                    break;
                case 5:
                    handleDeleteShipment();
                    break;
                case 6:
                    handleSaveToFile();
                    break;
                case 7:
                    handleLoadFromFile();
                    break;
                case 8:
                    running = handleExit();
                    break;
                default:
                    printError("Pilihan tidak valid! Silakan masukkan nomor menu antara 1 sampai 8.");
            }

            if (running) {
                pause();
            }
        }
        System.out.println("\nTerima kasih telah menggunakan Sistem Manajemen Ekspedisi Nusantara Cargo!");
    }

    private void printHeader() {
        System.out.println("=========================================================================================");
        System.out.println("            NUSANTARA CARGO LOGISTICS & FREIGHT MANAGEMENT SYSTEM (v2.0)                ");
        System.out.println("                   Solusi Pengiriman Cepat, Terintegrasi & Andal                        ");
        System.out.println("=========================================================================================");
        if (hasUnsavedChanges) {
            System.out.println(" [!] Perhatian: Terdapat perubahan data di memori yang BELUM DISIMPAN ke file CSV.");
        } else {
            System.out.println(" [v] Status: Seluruh data telah tersimpan sinkron dengan file CSV.");
        }
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    private void printMainMenu() {
        System.out.println(" 1. Buat Pengiriman Kargo Baru (Regular / Cargo Volume / Cold-Chain)");
        System.out.println(" 2. Lihat Semua Daftar Pengiriman Kargo (Tampilan Polimorfik & Biaya)");
        System.out.println(" 3. Cari Resi & Tambah Update Riwayat Tracking Paket");
        System.out.println(" 4. Kelola Manifest Kurir & Armada (Assign Paket & Uji Kapasitas Muatan)");
        System.out.println(" 5. Hapus Data Pengiriman");
        System.out.println(" 6. Simpan Seluruh Data ke File CSV (" + DEFAULT_CSV_PATH + ")");
        System.out.println(" 7. Muat Ulang Data dari File CSV");
        System.out.println(" 8. Keluar dari Aplikasi");
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    // --- MENU 1: Buat Pengiriman Baru ---
    private void handleCreateShipment() {
        System.out.println("=== FORMULIR PENDAFTARAN PENGIRIMAN KARGO BARU ===");
        System.out.println("Pilih Tipe Layanan:");
        System.out.println(" 1. Regular Cargo (Hitungan tarif murni berdasarkan berat aktual)");
        System.out.println(" 2. Cargo Volume (Hitungan berat volumetrik PxLxT/6000 + Biaya Pallet)");
        System.out.println(" 3. Cold-Chain (Kontrol suhu termal -25 C s/d 8 C, max transit 24 jam)");
        int typeChoice = readInt("Pilih Tipe [1-3]: ");

        if (typeChoice < 1 || typeChoice > 3) {
            printError("Tipe layanan tidak valid!");
            return;
        }

        try {
            String resi = readNonEmptyString("Nomor Resi (misal: NCG-1005): ");
            if (shipmentRepo.existsByTrackingNumber(resi)) {
                printError("Gagal! Nomor resi '" + resi + "' sudah ada di sistem!");
                return;
            }

            System.out.println("\n-- Informasi Pengirim (Customer) --");
            String custId = readNonEmptyString("ID Pengirim (misal: CUST-010): ");
            String custName = readNonEmptyString("Nama Pengirim: ");
            String custPhone = readNonEmptyString("Nomor Telepon Pengirim: ");
            String custAddr = readNonEmptyString("Alamat Lengkap Penerima: ");
            Customer sender = new Customer(custId, custName, custPhone, custAddr);

            System.out.println("\n-- Informasi Penerima & Tujuan --");
            String receiverName = readNonEmptyString("Nama Penerima: ");
            String destCity = readNonEmptyString("Kota Tujuan: ");
            double actualWeight = readDouble("Berat Aktual Kargo (kg): ");
            double baseRate = readDouble("Tarif Dasar per kg (Rp): ");
            int transitHours = readInt("Estimasi Waktu Transit (jam): ");

            Shipment newShipment;
            switch (typeChoice) {
                case 1:
                    newShipment = new RegularShipment(resi, sender, receiverName, destCity, actualWeight, baseRate, transitHours);
                    break;
                case 2:
                    System.out.println("\n-- Parameter Kargo Volumetrik --");
                    double length = readDouble("Panjang (cm): ");
                    double width = readDouble("Lebar (cm): ");
                    double height = readDouble("Tinggi (cm): ");
                    double palletFee = readDouble("Biaya Penanganan Pallet Kayu (Rp, default 25000): ");
                    newShipment = new CargoVolumeShipment(resi, sender, receiverName, destCity, actualWeight, baseRate, transitHours, length, width, height, palletFee);
                    break;
                case 3:
                    System.out.println("\n-- Parameter Rantai Pendingin (Cold-Chain) --");
                    double targetTemp = readDouble("Suhu Target Pendingin (-25.0 s/d 8.0 Celsius): ");
                    double surcharge = readDouble("Surcharge Pendingin per kg (Rp, default 5000): ");
                    // Bisa melempar SpoilageRiskException jika transitHours > 24
                    newShipment = new ColdChainShipment(resi, sender, receiverName, destCity, actualWeight, baseRate, transitHours, targetTemp, surcharge);
                    break;
                default:
                    return;
            }

            shipmentRepo.addShipment(newShipment);
            this.hasUnsavedChanges = true;
            printSuccess("Pengiriman kargo baru dengan resi " + resi + " berhasil didaftarkan!");
            System.out.printf("Detail Kalkulasi: Berat Chargeable = %.2f kg | Total Ongkir = Rp %,.2f%n", 
                    newShipment.getChargeableWeight(), newShipment.calculateTotalCost());

        } catch (SpoilageRiskException e) {
            printError("[ATURAN BISNIS COLD-CHAIN DILANGGAR] " + e.getMessage());
            System.out.println(">> Solusi: Gunakan rute ekspres atau kurangi estimasi transit <= 24 jam untuk muatan pendingin.");
        } catch (InvalidShipmentException e) {
            printError("[DATA TIDAK VALID] " + e.getMessage());
        } catch (Exception e) {
            printError("Terjadi kesalahan sistem: " + e.getMessage());
        }
    }

    // --- MENU 2: Lihat Semua Pengiriman (Polimorfik) ---
    private void handleViewAllShipments() {
        List<Shipment> list = shipmentRepo.getAllShipments();
        System.out.println("=================================== DAFTAR SEMUA PENGIRIMAN KARGO ===================================");
        if (list.isEmpty()) {
            System.out.println("Belum ada data kargo di dalam sistem.");
            return;
        }

        System.out.printf("%-4s | %-10s | %-12s | %-16s | %-12s | %-10s | %-12s | %-15s%n",
                "NO", "NO RESI", "TIPE", "PENGIRIM", "PENERIMA", "TUJUAN", "CHARGE WT", "TOTAL BIAYA");
        System.out.println("-----------------------------------------------------------------------------------------------------");

        double grandTotalRevenue = 0.0;
        double grandTotalWeight = 0.0;

        for (int i = 0; i < list.size(); i++) {
            Shipment s = list.get(i);
            double cw = s.getChargeableWeight();
            double cost = s.calculateTotalCost();
            grandTotalWeight += cw;
            grandTotalRevenue += cost;

            System.out.printf("%-4d | %-10s | %-12s | %-16s | %-12s | %-10s | %7.1f kg | Rp %,12.2f%n",
                    (i + 1), s.getTrackingNumber(), s.getShipmentType(), 
                    truncate(s.getSender().getName(), 16), 
                    truncate(s.getReceiverName(), 12), 
                    truncate(s.getDestinationCity(), 10), 
                    cw, cost);
        }
        System.out.println("-----------------------------------------------------------------------------------------------------");
        System.out.printf("TOTAL: %d Kargo Terdaftar | Total Beban Muatan: %.1f kg | Total Omset Logistik: Rp %,.2f%n",
                list.size(), grandTotalWeight, grandTotalRevenue);
        System.out.println("=====================================================================================================");
    }

    // --- MENU 3: Cari Resi & Update Tracking ---
    private void handleSearchAndUpdateTracking() {
        System.out.println("=== PENCARIAN RESI & PEMBARUAN STATUS TRACKING ===");
        String resi = readNonEmptyString("Masukkan Nomor Resi yang dicari: ");
        Optional<Shipment> opt = shipmentRepo.findByTrackingNumber(resi);

        if (!opt.isPresent()) {
            printError("Resi kargo '" + resi + "' tidak ditemukan dalam sistem!");
            return;
        }

        Shipment s = opt.get();
        System.out.println("\n-- Informasi Rinci Kargo --");
        System.out.println(s);
        System.out.println("Pengirim : " + s.getSender());
        System.out.println("Penerima : " + s.getReceiverName() + " (Tujuan: " + s.getDestinationCity() + ")");
        System.out.println();
        System.out.println(s.getTrackingHistory());

        System.out.println("Opsi Tambahan:");
        System.out.println(" 1. Tambah Update Riwayat Perjalanan (Tracking)");
        System.out.println(" 2. Kembali ke Menu Utama");
        int sub = readInt("Pilih: ");
        if (sub == 1) {
            String lokasi = readNonEmptyString("Lokasi Terkini / Hub Transit: ");
            String status = readNonEmptyString("Keterangan Status Paket: ");
            s.addTrackingUpdate(lokasi, status);
            this.hasUnsavedChanges = true;
            printSuccess("Status tracking untuk resi " + resi + " berhasil ditambahkan!");
        }
    }

    // --- MENU 4: Kelola Manifest Kurir ---
    private void handleManageManifest() {
        System.out.println("=== MANAJEMEN MANIFEST DAN PENUGASAN ARMADA KURIR ===");
        System.out.println(" 1. Buat Lembar Manifest Baru");
        System.out.println(" 2. Muat Kargo ke dalam Manifest (Assign Paket & Validasi Muatan Maksimal)");
        System.out.println(" 3. Lihat Semua Manifest Pengiriman");
        int sub = readInt("Pilih Opsi [1-3]: ");

        switch (sub) {
            case 1:
                createNewManifest();
                break;
            case 2:
                assignShipmentToManifest();
                break;
            case 3:
                viewAllManifests();
                break;
            default:
                printError("Pilihan tidak valid!");
        }
    }

    private void createNewManifest() {
        System.out.println("\n-- Pembuatan Manifest Baru --");
        String manifestId = readNonEmptyString("ID Manifest Baru (misal: MNF-001): ");
        if (manifestRepo.findManifestById(manifestId).isPresent()) {
            printError("Manifest dengan ID " + manifestId + " sudah ada!");
            return;
        }

        List<Courier> couriers = manifestRepo.getAllCouriers();
        System.out.println("\nDaftar Armada Kurir yang Siap:");
        for (int i = 0; i < couriers.size(); i++) {
            System.out.printf(" %d. %s%n", (i + 1), couriers.get(i));
        }
        int cIdx = readInt("Pilih Nomor Kurir Penanggung Jawab [1-" + couriers.size() + "]: ") - 1;
        if (cIdx < 0 || cIdx >= couriers.size()) {
            printError("Pilihan kurir tidak valid!");
            return;
        }

        try {
            DeliveryManifest m = new DeliveryManifest(manifestId, couriers.get(cIdx));
            manifestRepo.addManifest(m);
            printSuccess("Manifest " + manifestId + " berhasil dibuat dengan penanggung jawab armada: " + couriers.get(cIdx).getName());
        } catch (InvalidShipmentException e) {
            printError(e.getMessage());
        }
    }

    private void assignShipmentToManifest() {
        System.out.println("\n-- Muat Kargo ke Manifest --");
        List<DeliveryManifest> manifests = manifestRepo.getAllManifests();
        if (manifests.isEmpty()) {
            printError("Belum ada manifest aktif! Silakan buat manifest terlebih dahulu.");
            return;
        }

        for (int i = 0; i < manifests.size(); i++) {
            System.out.printf(" %d. %s%n", (i + 1), manifests.get(i));
        }
        int mIdx = readInt("Pilih Nomor Manifest [1-" + manifests.size() + "]: ") - 1;
        if (mIdx < 0 || mIdx >= manifests.size()) {
            printError("Pilihan manifest tidak valid!");
            return;
        }
        DeliveryManifest selectedManifest = manifests.get(mIdx);

        String resi = readNonEmptyString("Masukkan Nomor Resi Kargo yang ingin dimuat: ");
        Optional<Shipment> optShipment = shipmentRepo.findByTrackingNumber(resi);
        if (!optShipment.isPresent()) {
            printError("Resi kargo '" + resi + "' tidak ditemukan dalam sistem!");
            return;
        }
        Shipment shipment = optShipment.get();

        System.out.println("Gunakan Jalur Prioritas Pengantaran?");
        System.out.println(" 1. Ya (Tempatkan di antrean pertama)");
        System.out.println(" 2. Tidak (Antrean standar reguler)");
        int priorityChoice = readInt("Pilih [1-2]: ");
        boolean isPriority = (priorityChoice == 1);

        try {
            // Pemanggilan Overloaded Method: addShipment(s, priority)
            selectedManifest.addShipment(shipment, isPriority);
            this.hasUnsavedChanges = true;
            printSuccess(String.format("Kargo [%s] berhasil dimuat ke Manifest %s! (Beban: %.1f kg, Total Muatan Saat Ini: %.1f / %.1f kg)",
                    resi, selectedManifest.getManifestId(), shipment.getChargeableWeight(), 
                    selectedManifest.getTotalChargeableWeight(), selectedManifest.getCourier().getMaxCapacityKg()));
        } catch (RouteMismatchException e) {
            printError("[RUTE WILAYAH TIDAK SESUAI / MISMATCH] " + e.getMessage());
            System.out.println(">> Solusi: Masukkan kargo ke manifest kurir dengan rute tujuan yang sama.");
        } catch (OvercapacityException e) {
            printError("[KELEBIHAN KAPASITAS / OVERCAPACITY] " + e.getMessage());
            System.out.println(">> Solusi: Pisahkan kargo ke manifest kurir lain atau gunakan armada berkapasitas lebih besar.");
        } catch (InvalidShipmentException e) {
            printError("[VALIDASI MANIFEST GAGAL] " + e.getMessage());
        }
    }

    private void viewAllManifests() {
        List<DeliveryManifest> manifests = manifestRepo.getAllManifests();
        System.out.println("\n============================= DAFTAR MANIFEST PENGIRIMAN =============================");
        if (manifests.isEmpty()) {
            System.out.println("Belum ada manifest pengiriman yang dibuat.");
            return;
        }
        for (DeliveryManifest m : manifests) {
            System.out.println(m);
            List<Shipment> items = m.getShipments();
            if (items.isEmpty()) {
                System.out.println("   (Belum ada kargo yang dimuat ke manifest ini)");
            } else {
                for (int j = 0; j < items.size(); j++) {
                    Shipment it = items.get(j);
                    System.out.printf("   [%d] Resi: %-10s | Tipe: %-12s | Tujuan: %-10s | Berat Tertagih: %.1f kg | Biaya: Rp %,.2f%n",
                            (j + 1), it.getTrackingNumber(), it.getShipmentType(), it.getDestinationCity(), it.getChargeableWeight(), it.calculateTotalCost());
                }
            }
            System.out.println("---------------------------------------------------------------------------------------");
        }
    }

    // --- MENU 5: Hapus Pengiriman ---
    private void handleDeleteShipment() {
        System.out.println("=== PENGHAPUSAN DATA PENGIRIMAN KARGO ===");
        String resi = readNonEmptyString("Masukkan Nomor Resi yang ingin dihapus: ");
        Optional<Shipment> opt = shipmentRepo.findByTrackingNumber(resi);

        if (!opt.isPresent()) {
            printError("Resi kargo '" + resi + "' tidak ditemukan!");
            return;
        }

        Shipment s = opt.get();
        System.out.println("Data yang akan dihapus: " + s);
        String confirm = readNonEmptyString("Apakah Anda yakin ingin menghapus data kargo ini? (y/n): ");
        if (confirm.equalsIgnoreCase("y") || confirm.equalsIgnoreCase("ya")) {
            shipmentRepo.removeShipment(resi);
            this.hasUnsavedChanges = true;
            printSuccess("Data kargo dengan nomor resi " + resi + " berhasil dihapus dari sistem.");
        } else {
            System.out.println("[INFO] Penghapusan data dibatalkan.");
        }
    }

    // --- MENU 6: Simpan ke File CSV ---
    private void handleSaveToFile() {
        System.out.println("=== SIMPAN DATA KARGO KE BERKAS FILE CSV ===");
        System.out.println("Menyimpan ke lokasi default: " + DEFAULT_CSV_PATH);
        try {
            shipmentRepo.saveToFile(DEFAULT_CSV_PATH);
            this.hasUnsavedChanges = false;
            printSuccess("Data seluruh kargo (" + shipmentRepo.getAllShipments().size() + " data) berhasil disimpan ke " + DEFAULT_CSV_PATH);
        } catch (IOException e) {
            printError("Gagal menulis ke berkas file: " + e.getMessage());
        }
    }

    // --- MENU 7: Muat Ulang dari File CSV ---
    private void handleLoadFromFile() {
        System.out.println("=== MUAT ULANG DATA DARI BERKAS FILE CSV ===");
        if (hasUnsavedChanges) {
            System.out.println("[PERINGATAN] Ada data di memori yang belum disimpan ke file.");
            String conf = readNonEmptyString("Memuat ulang file akan menimpa data di memori saat ini. Lanjutkan? (y/n): ");
            if (!conf.equalsIgnoreCase("y") && !conf.equalsIgnoreCase("ya")) {
                System.out.println("[INFO] Operasi muat ulang dibatalkan.");
                return;
            }
        }

        try {
            int count = shipmentRepo.loadFromFile(DEFAULT_CSV_PATH);
            this.hasUnsavedChanges = false;
            printSuccess("Berhasil memuat " + count + " data kargo dari file " + DEFAULT_CSV_PATH);
        } catch (FileNotFoundException e) {
            printError("Berkas tidak ditemukan: " + DEFAULT_CSV_PATH);
        } catch (SpoilageRiskException | InvalidShipmentException e) {
            printError("Gagal memuat data (Aturan Domain Dilanggar): " + e.getMessage());
        } catch (Exception e) {
            printError("Gagal memproses file: " + e.getMessage());
        }
    }

    // --- MENU 8: Keluar ---
    private boolean handleExit() {
        if (hasUnsavedChanges) {
            System.out.println("\n[PERINGATAN] Terdapat perubahan data kargo yang BELUM DISIMPAN ke file CSV!");
            System.out.println(" 1. Simpan dan Keluar");
            System.out.println(" 2. Keluar Langsung (Abaikan Perubahan)");
            System.out.println(" 3. Batal Keluar");
            int choice = readInt("Pilih opsi [1-3]: ");
            if (choice == 1) {
                try {
                    shipmentRepo.saveToFile(DEFAULT_CSV_PATH);
                    printSuccess("Data berhasil disimpan otomatis sebelum keluar.");
                    return false; // Stop loop
                } catch (IOException e) {
                    printError("Gagal menyimpan data otomatis: " + e.getMessage());
                    return true; // Don't exit on save failure
                }
            } else if (choice == 2) {
                return false; // Exit without saving
            } else {
                return true; // Keep running
            }
        }
        return false; // No unsaved changes, exit immediately
    }

    // --- Helper Methods untuk Input Aman & Validasi CLI ---
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 8; // Default to exit if input stream ends
            }
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("   [!] Input tidak valid: Masukkan bilangan bulat (angka).");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0.0;
            }
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("   [!] Input tidak valid: Masukkan nilai desimal/angka yang valid.");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "DEFAULT";
            }
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("   [!] Input tidak boleh kosong.");
        }
    }

    private void printSuccess(String msg) {
        System.out.println("\n[BERHASIL] " + msg);
    }

    private void printError(String msg) {
        System.out.println("\n[ERROR] " + msg);
    }

    private void pause() {
        System.out.print("\nTekan [ENTER] untuk melanjutkan ke menu utama...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
        System.out.println();
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "-";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 2) + "..";
    }
}
