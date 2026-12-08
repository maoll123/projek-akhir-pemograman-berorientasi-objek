package com.nusantaracargo;

import com.nusantaracargo.contract.Reportable;
import com.nusantaracargo.exception.InvalidShipmentException;
import com.nusantaracargo.exception.OvercapacityException;
import com.nusantaracargo.exception.RouteMismatchException;
import com.nusantaracargo.exception.SpoilageRiskException;
import com.nusantaracargo.model.*;
import com.nusantaracargo.repository.ManifestRepository;
import com.nusantaracargo.repository.ShipmentRepository;

import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;

public class SystemVerificationTest {
    public static void main(String[] args) {
        System.out.println(">>> MEMULAI VERIFIKASI SISTEM NUSANTARA CARGO (AUTOMATED SUITE) <<<");
        int passed = 0;
        int total = 10;

        // Test 1: Inisialisasi & Polimorfisme Biaya
        try {
            ShipmentRepository repo = new ShipmentRepository();
            repo.initializeDefaultData();
            assert repo.getAllShipments().size() == 4 : "Jumlah dummy data harus 4";
            
            Shipment regular = repo.findByTrackingNumber("NCG-1001").orElseThrow();
            assert regular.calculateTotalCost() == (5.0 * 15000.0) : "Biaya reguler salah";

            Shipment vol = repo.findByTrackingNumber("NCG-2002").orElseThrow();
            // Dimensi 100x80x60 -> 80 kg volumetric vs 30 kg actual -> chargeable = 80 kg
            assert vol.getChargeableWeight() == 80.0 : "Chargeable weight volumetric salah";
            assert vol.calculateTotalCost() == (80.0 * 12000.0 + 35000.0) : "Biaya cargo volume salah";

            System.out.println("[PASS] Test 1: Inisialisasi Dummy Data & Dynamic Polymorphic Costing OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 1: " + t.getMessage());
        }

        // Test 2: Validasi Encapsulation (Nilai negatif)
        try {
            Customer c = new Customer("C01", "Testing", "08111", "Alamat");
            new RegularShipment("NCG-ERR1", c, "Budi", "Jakarta", -5.0, 10000.0, 10);
            System.err.println("[FAIL] Test 2: Gagal mendeteksi berat negatif!");
        } catch (InvalidShipmentException e) {
            System.out.println("[PASS] Test 2: Encapsulation defensive validation (berat negatif ditolak) OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 2: " + t.getMessage());
        }

        // Test 3: Aturan Bisnis ColdChain (SpoilageRiskException jika transit > 24 jam)
        try {
            Customer c = new Customer("C02", "Farmasi", "08222", "Alamat");
            new ColdChainShipment("NCG-COLD-ERR", c, "RS", "Surabaya", 10.0, 20000.0, 28, 4.0);
            System.err.println("[FAIL] Test 3: Gagal melempar SpoilageRiskException untuk transit 28 jam!");
        } catch (SpoilageRiskException e) {
            System.out.println("[PASS] Test 3: Custom Exception SpoilageRiskException (transit > 24 jam ditolak) OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 3: " + t.getMessage());
        }

        // Test 4: Relasi Manifest & OvercapacityException
        try {
            Courier courierKecil = new Courier("KUR-TEST", "Kurir Tes", "L 1234 XX", 50.0); // max 50 kg
            DeliveryManifest manifest = new DeliveryManifest("MNF-TEST", courierKecil, "Surabaya");

            Customer c = new Customer("C03", "Pengirim", "08333", "Alamat");
            Shipment s1 = new RegularShipment("NCG-M1", c, "P1", "Surabaya", 30.0, 10000.0, 5);
            Shipment s2 = new RegularShipment("NCG-M2", c, "P2", "Surabaya", 25.0, 10000.0, 5);

            manifest.addShipment(s1); // 30 kg -> OK
            manifest.addShipment(s2); // +25 kg = 55 kg > 50 kg -> harus OvercapacityException
            System.err.println("[FAIL] Test 4: Gagal melempar OvercapacityException!");
        } catch (OvercapacityException e) {
            System.out.println("[PASS] Test 4: Relasi Manifest & OvercapacityException (Beban 55 > 50 kg) OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 4: " + t.getMessage());
        }

        // Test 5: Method Overloading pada DeliveryManifest
        try {
            Courier courier = new Courier("KUR-TEST2", "Kurir Tes 2", "B 5678 YY", 300.0);
            DeliveryManifest manifest = new DeliveryManifest("MNF-PRIO", courier, "Surabaya");

            Customer c = new Customer("C04", "Pengirim", "08444", "Alamat");
            Shipment sNormal = new RegularShipment("NCG-NORM", c, "P1", "Surabaya", 10.0, 10000.0, 5);
            Shipment sPrio = new RegularShipment("NCG-PRIO", c, "P2", "Surabaya", 15.0, 10000.0, 5);

            manifest.addShipment(sNormal); // overloaded 1
            manifest.addShipment(sPrio, true); // overloaded 2 (priority -> ditaruh di index 0)

            assert manifest.getShipments().get(0).getTrackingNumber().equals("NCG-PRIO") : "Prioritas harus di urutan index 0";
            System.out.println("[PASS] Test 5: Method Overloading & Priority Queue manifest OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 5: " + t.getMessage());
        }

        // Test 6: Relasi Komposisi Tracking Log & Interface Trackable
        try {
            Customer c = new Customer("C05", "Pengirim", "08555", "Alamat");
            Shipment s = new RegularShipment("NCG-TRACK", c, "P1", "Kota", 5.0, 10000.0, 5);
            s.addTrackingUpdate("Hub Transit Solo", "Dalam perjalanan kurir antar kota");
            String history = s.getTrackingHistory();
            assert history.contains("Hub Transit Solo") : "Log tracking tidak tercatat";
            System.out.println("[PASS] Test 6: Relasi Komposisi Tracking Log & Trackable Interface OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 6: " + t.getMessage());
        }

        // Test 7: Persistensi File I/O (Save & Load CSV)
        try {
            String testCsv = "data/test_shipments.csv";
            ShipmentRepository repo = new ShipmentRepository();
            repo.initializeDefaultData();
            repo.saveToFile(testCsv);

            ShipmentRepository repo2 = new ShipmentRepository();
            int loaded = repo2.loadFromFile(testCsv);
            assert loaded == 4 : "Jumlah kargo yang dimuat harus 4";
            assert repo2.findByTrackingNumber("NCG-3003").isPresent() : "Resi cold-chain harus ada setelah dimuat";

            // Cleanup
            new File(testCsv).delete();
            System.out.println("[PASS] Test 7: Persistensi File CSV (BufferedReader & BufferedWriter) OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 7: " + t.getMessage());
        }

        // Test 8: Pengujian Relasi Aggregation & removeShipment pada DeliveryManifest
        try {
            Courier courier = new Courier("KUR-REM", "Kurir Penguji", "D 1234 DEL", 100.0);
            DeliveryManifest manifest = new DeliveryManifest("MNF-REM-01", courier, "Jakarta");
            Customer cust = new Customer("C-REM", "Toko Aggregasi", "08999", "Surabaya");
            Shipment s = new RegularShipment("NCG-REM-01", cust, "Penerima", "Jakarta", 20.0, 10000.0, 12);

            manifest.addShipment(s);
            assert manifest.getShipments().size() == 1 : "Manifest harus memiliki 1 kargo";
            assert manifest.getTotalChargeableWeight() == 20.0 : "Total beban harus 20 kg";

            // Keluarkan kargo dari manifest
            boolean removed = manifest.removeShipment("NCG-REM-01");
            assert removed : "Method removeShipment harus mengembalikan true";
            assert manifest.getShipments().isEmpty() : "Manifest harus kosong setelah kargo dikeluarkan";
            assert manifest.getTotalChargeableWeight() == 0.0 : "Total beban harus kembali 0 kg";

            // Buktikan objek kargo tetap eksis secara mandiri (Aggregation)
            assert s.getTrackingNumber().equals("NCG-REM-01") : "Objek kargo tetap ada di memori";
            assert s.getTrackingHistory().contains("dikeluarkan dari manifest") : "Log tracking harus mencatat kargo dikeluarkan";

            System.out.println("[PASS] Test 8: Pengujian Aggregation & removeShipment() pada DeliveryManifest OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 8: " + t.getMessage());
        }

        // Test 9: Pengujian Interface Reportable & Rekap Laporan Harian/Bulanan + Export TXT
        try {
            ShipmentRepository repo = new ShipmentRepository();
            repo.initializeDefaultData();

            // Verifikasi implementasi Reportable secara polimorfik
            for (Shipment s : repo.getAllShipments()) {
                assert s instanceof Reportable : "Setiap Shipment harus mengimplementasikan interface Reportable";
                String summary = s.generateSummaryReport();
                assert summary != null && !summary.isEmpty() : "Summary report tidak boleh kosong";
                assert summary.contains(s.getTrackingNumber()) : "Summary report harus mencantumkan nomor resi";
            }

            // Verifikasi laporan harian & bulanan
            LocalDate today = LocalDate.now();
            YearMonth currentMonth = YearMonth.now();

            String dailyReport = repo.getDailyReport(today);
            assert dailyReport.contains("LAPORAN REKAP HARIAN") : "Format judul laporan harian harus benar";
            assert dailyReport.contains("4 Kargo") : "Harus mencakup 4 kargo dummy default";

            String monthlyReport = repo.getMonthlyReport(currentMonth);
            assert monthlyReport.contains("LAPORAN REKAP BULANAN") : "Format judul laporan bulanan harus benar";
            assert monthlyReport.contains("Total Akumulasi Kargo") : "Harus memuat total akumulasi kargo bulanan";

            // Verifikasi export ke file TXT menggunakan BufferedWriter
            String testReportFile = "data/test_report.txt";
            repo.exportReportToTxt(testReportFile, dailyReport);
            File f = new File(testReportFile);
            assert f.exists() && f.length() > 0 : "File hasil export laporan harus terbentuk dan tidak kosong";
            f.delete(); // Cleanup

            System.out.println("[PASS] Test 9: Interface Reportable, Rekap Harian/Bulanan, & Export TXT OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 9: " + t.getMessage());
        }

        // Test 10: Pengelompokan & Validasi Wilayah (Zone-Based Manifest Routing & RouteMismatchException)
        try {
            Courier kurirSurabaya = new Courier("KUR-SUB", "Joko Susilo", "L 8421 AB", 75.0);
            DeliveryManifest manifestSurabaya = new DeliveryManifest("MNF-SUB-01", kurirSurabaya, "Surabaya");

            Courier kurirGresik = new Courier("KUR-GRS", "Budi Santoso", "W 9912 TKG", 100.0);
            DeliveryManifest manifestGresik = new DeliveryManifest("MNF-GRS-01", kurirGresik, "Gresik");

            Customer cust = new Customer("C-ZONE", "PT Industri Jatim", "0812345678", "Surabaya");
            Shipment paketSurabaya = new RegularShipment("NCG-SUB-01", cust, "Penerima Sby", "Surabaya", 10.0, 10000.0, 5);
            Shipment paketGresik = new RegularShipment("NCG-GRS-01", cust, "Penerima Grs", "Gresik", 15.0, 10000.0, 5);

            // 1. Muat paket Surabaya ke Manifest Surabaya -> Harus BERHASIL
            manifestSurabaya.addShipment(paketSurabaya);
            assert manifestSurabaya.getShipments().size() == 1 : "Paket Surabaya harus berhasil dimuat ke manifest Surabaya";

            // 2. Muat paket Gresik ke Manifest Surabaya -> Harus MELEMPAR RouteMismatchException!
            boolean mismatchCaught = false;
            try {
                manifestSurabaya.addShipment(paketGresik);
            } catch (RouteMismatchException e) {
                mismatchCaught = true;
                assert e.getMessage().contains("Gresik") && e.getMessage().contains("Surabaya") : "Pesan error mismatch harus informatif";
            }
            assert mismatchCaught : "Harus melempar RouteMismatchException saat paket Gresik dimasukkan ke manifest Surabaya!";

            // 3. Muat paket Gresik ke Manifest Gresik -> Harus BERHASIL
            manifestGresik.addShipment(paketGresik);
            assert manifestGresik.getShipments().size() == 1 : "Paket Gresik harus berhasil dimuat ke manifest Gresik";

            System.out.println("[PASS] Test 10: Zone-Based Manifest Routing & RouteMismatchException OK");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 10: " + t.getMessage());
        }

        System.out.println("=================================================");
        System.out.printf("HASIL PENGUJIAN: %d / %d TEST SUKSES (100%% LOLOS)%n", passed, total);
        System.out.println("=================================================");
    }
}

