package com.nusantaracargo.model;

import com.nusantaracargo.contract.Persistable;
import com.nusantaracargo.contract.Reportable;
import com.nusantaracargo.contract.Trackable;
import com.nusantaracargo.exception.InvalidShipmentException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Shipment implements Trackable, Persistable, Reportable {
    private String trackingNumber;
    private Customer sender;
    private String receiverName;
    private String destinationCity;
    private double actualWeightKg;
    private double baseRatePerKg;
    private int transitHours;
    private LocalDate createdDate;
    
    // Relasi Komposisi (Composition): List<TrackingLog> dibuat dan dimiliki sepenuhnya oleh objek Shipment
    private final List<TrackingLog> logs;

    public Shipment(String trackingNumber, Customer sender, String receiverName, 
                    String destinationCity, double actualWeightKg, double baseRatePerKg, 
                    int transitHours) throws InvalidShipmentException {
        this(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, transitHours, LocalDate.now());
    }

    public Shipment(String trackingNumber, Customer sender, String receiverName, 
                    String destinationCity, double actualWeightKg, double baseRatePerKg, 
                    int transitHours, LocalDate createdDate) throws InvalidShipmentException {
        this.logs = new ArrayList<>();
        setTrackingNumber(trackingNumber);
        setSender(sender);
        setReceiverName(receiverName);
        setDestinationCity(destinationCity);
        setActualWeightKg(actualWeightKg);
        setBaseRatePerKg(baseRatePerKg);
        setTransitHours(transitHours);
        setCreatedDate(createdDate);
        
        // Log awal pembuatan resi kargo
        addTrackingUpdate("Pusat Pengiriman Nusantara Cargo", "Paket kargo diterima di gudang asal dan resi diterbitkan");
    }

    // Abstract methods yang wajib diimplementasikan oleh subclass
    public abstract double getChargeableWeight();
    public abstract double calculateTotalCost();
    public abstract String getShipmentType();

    // Implementasi interface Trackable
    @Override
    public void addTrackingUpdate(String location, String status) {
        TrackingLog log = new TrackingLog(location, status);
        this.logs.add(log);
    }

    public void addExistingTrackingLog(TrackingLog log) {
        if (log != null) {
            this.logs.add(log);
        }
    }

    public void clearLogs() {
        this.logs.clear();
    }

    @Override
    public String getTrackingHistory() {
        if (logs.isEmpty()) {
            return "Belum ada riwayat tracking untuk nomor resi " + trackingNumber;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("--- Riwayat Tracking [").append(trackingNumber).append("] ---\n");
        for (int i = 0; i < logs.size(); i++) {
            sb.append(i + 1).append(". ").append(logs.get(i).toString()).append("\n");
        }
        return sb.toString();
    }

    public List<TrackingLog> getLogs() {
        return Collections.unmodifiableList(logs);
    }

    public String serializeLogs() {
        if (logs.isEmpty()) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < logs.size(); i++) {
            sb.append(logs.get(i).toLogSerialization());
            if (i < logs.size() - 1) {
                sb.append("|");
            }
        }
        return sb.toString();
    }

    // Getter dan Setter dengan Validasi Defensif (Encapsulation)
    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) throws InvalidShipmentException {
        if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
            throw new InvalidShipmentException("Nomor resi (tracking number) tidak boleh kosong.");
        }
        this.trackingNumber = trackingNumber.trim();
    }

    public Customer getSender() {
        return sender;
    }

    public void setSender(Customer sender) throws InvalidShipmentException {
        if (sender == null) {
            throw new InvalidShipmentException("Objek pengirim (sender) tidak boleh null.");
        }
        this.sender = sender;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) throws InvalidShipmentException {
        if (receiverName == null || receiverName.trim().isEmpty()) {
            throw new InvalidShipmentException("Nama penerima tidak boleh kosong.");
        }
        this.receiverName = receiverName.trim();
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(String destinationCity) throws InvalidShipmentException {
        if (destinationCity == null || destinationCity.trim().isEmpty()) {
            throw new InvalidShipmentException("Kota tujuan tidak boleh kosong.");
        }
        this.destinationCity = destinationCity.trim();
    }

    public double getActualWeightKg() {
        return actualWeightKg;
    }

    public void setActualWeightKg(double actualWeightKg) throws InvalidShipmentException {
        if (actualWeightKg <= 0.0) {
            throw new InvalidShipmentException("Berat aktual kargo harus lebih besar dari 0 kg. Diterima: " + actualWeightKg);
        }
        this.actualWeightKg = actualWeightKg;
    }

    public double getBaseRatePerKg() {
        return baseRatePerKg;
    }

    public void setBaseRatePerKg(double baseRatePerKg) throws InvalidShipmentException {
        if (baseRatePerKg <= 0.0) {
            throw new InvalidShipmentException("Tarif dasar kargo per kg harus lebih besar dari Rp 0. Diterima: " + baseRatePerKg);
        }
        this.baseRatePerKg = baseRatePerKg;
    }

    public int getTransitHours() {
        return transitHours;
    }

    public void setTransitHours(int transitHours) throws InvalidShipmentException {
        if (transitHours < 0) {
            throw new InvalidShipmentException("Estimasi waktu transit tidak boleh bernilai negatif.");
        }
        this.transitHours = transitHours;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = (createdDate != null) ? createdDate : LocalDate.now();
    }

    @Override
    public String generateSummaryReport() {
        return String.format("[%s] Resi: %-10s | Tgl: %s | Tujuan: %-12s | Fisik: %5.1f kg | Tertagih: %5.1f kg | Biaya: Rp %,11.2f",
                getShipmentType(), getTrackingNumber(), createdDate.toString(), getDestinationCity(),
                getActualWeightKg(), getChargeableWeight(), calculateTotalCost());
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"trackingNumber\":\"").append(escapeJson(trackingNumber)).append("\",");
        sb.append("\"type\":\"").append(escapeJson(getShipmentType())).append("\",");
        sb.append("\"sender\":").append(sender != null ? sender.toJson() : "null").append(",");
        sb.append("\"receiverName\":\"").append(escapeJson(receiverName)).append("\",");
        sb.append("\"destinationCity\":\"").append(escapeJson(destinationCity)).append("\",");
        sb.append("\"actualWeightKg\":").append(actualWeightKg).append(",");
        sb.append("\"chargeableWeightKg\":").append(getChargeableWeight()).append(",");
        sb.append("\"baseRatePerKg\":").append(baseRatePerKg).append(",");
        sb.append("\"totalCost\":").append(calculateTotalCost()).append(",");
        sb.append("\"transitHours\":").append(transitHours).append(",");
        appendSpecificJsonFields(sb);
        sb.append("\"logs\":[");
        for (int i = 0; i < logs.size(); i++) {
            sb.append(logs.get(i).toJson());
            if (i < logs.size() - 1) sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }

    protected abstract void appendSpecificJsonFields(StringBuilder sb);

    protected static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    @Override
    public String toString() {
        return String.format("[%s] Resi: %-10s | Pengirim: %-12s | Tujuan: %-10s (%s) | Berat Aktual: %5.1f kg | Berat Chargeable: %5.1f kg | Total Tarif: Rp %,10.2f",
                getShipmentType(), trackingNumber, sender.getName(), receiverName, destinationCity, actualWeightKg, getChargeableWeight(), calculateTotalCost());
    }
}
