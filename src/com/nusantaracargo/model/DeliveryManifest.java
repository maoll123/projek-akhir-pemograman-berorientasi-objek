package com.nusantaracargo.model;

import com.nusantaracargo.exception.InvalidShipmentException;
import com.nusantaracargo.exception.OvercapacityException;
import com.nusantaracargo.exception.RouteMismatchException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DeliveryManifest {
    private String manifestId;
    // Relasi Agregasi (Aggregation): Courier dan Shipment tetap eksis secara mandiri
    private Courier courier;
    private String targetRegion;
    private final List<Shipment> shipments;

    public DeliveryManifest(String manifestId, Courier courier, String targetRegion) throws InvalidShipmentException {
        setManifestId(manifestId);
        setCourier(courier);
        setTargetRegion(targetRegion);
        this.shipments = new ArrayList<>();
    }

    public DeliveryManifest(String manifestId, Courier courier) throws InvalidShipmentException {
        this(manifestId, courier, "Surabaya");
    }

    public String getManifestId() {
        return manifestId;
    }

    public void setManifestId(String manifestId) throws InvalidShipmentException {
        if (manifestId == null || manifestId.trim().isEmpty()) {
            throw new InvalidShipmentException("Manifest ID tidak boleh kosong.");
        }
        this.manifestId = manifestId.trim();
    }

    public Courier getCourier() {
        return courier;
    }

    public void setCourier(Courier courier) throws InvalidShipmentException {
        if (courier == null) {
            throw new InvalidShipmentException("Kurir tidak boleh bernilai null.");
        }
        this.courier = courier;
    }

    public String getTargetRegion() {
        return targetRegion;
    }

    public void setTargetRegion(String targetRegion) throws InvalidShipmentException {
        if (targetRegion == null || targetRegion.trim().isEmpty()) {
            throw new InvalidShipmentException("Wilayah tujuan manifest tidak boleh kosong.");
        }
        this.targetRegion = targetRegion.trim();
    }

    public List<Shipment> getShipments() {
        return Collections.unmodifiableList(shipments);
    }

    public double getTotalChargeableWeight() {
        double total = 0.0;
        for (Shipment s : shipments) {
            total += s.getChargeableWeight();
        }
        return total;
    }

    public double getTotalManifestValue() {
        double total = 0.0;
        for (Shipment s : shipments) {
            total += s.calculateTotalCost();
        }
        return total;
    }

    // Method Overloading 1: Menambahkan paket standar
    public void addShipment(Shipment s) throws OvercapacityException, InvalidShipmentException, RouteMismatchException {
        addShipment(s, false);
    }

    // Method Overloading 2: Menambahkan paket dengan opsi prioritas pengantaran
    public void addShipment(Shipment s, boolean priorityFlag) throws OvercapacityException, InvalidShipmentException, RouteMismatchException {
        if (s == null) {
            throw new InvalidShipmentException("Paket pengiriman tidak boleh null.");
        }

        // 1. Validasi Wilayah Pengiriman (Zone-Based Manifest Routing)
        if (targetRegion != null && !targetRegion.trim().isEmpty()) {
            if (s.getDestinationCity() == null || !s.getDestinationCity().trim().equalsIgnoreCase(this.targetRegion.trim())) {
                throw new RouteMismatchException(s.getDestinationCity(), this.targetRegion);
            }
        }

        // 2. Cek apakah paket sudah ada di dalam manifest
        for (Shipment existing : shipments) {
            if (existing.getTrackingNumber().equalsIgnoreCase(s.getTrackingNumber())) {
                throw new InvalidShipmentException("Paket dengan resi " + s.getTrackingNumber() + " sudah ada di manifest ini.");
            }
        }

        // 3. Cek kapasitas angkut armada
        double incomingWeight = s.getChargeableWeight();
        double currentWeight = getTotalChargeableWeight();
        double projectedWeight = currentWeight + incomingWeight;

        if (projectedWeight > courier.getMaxCapacityKg()) {
            throw new OvercapacityException(
                    "Gagal memuat kargo ke manifest " + manifestId + "! Muatan melebihi batas kapasitas kendaraan kurir.",
                    projectedWeight, courier.getMaxCapacityKg()
            );
        }

        if (priorityFlag) {
            shipments.add(0, s); // Ditempatkan di urutan terdepan untuk rute prioritas
            s.addTrackingUpdate("Armada Logistik " + courier.getName() + " (" + courier.getVehiclePlate() + ")", 
                    "Paket dimuat ke manifest prioritas: " + manifestId + " [Wilayah " + targetRegion + "]");
        } else {
            shipments.add(s);
            s.addTrackingUpdate("Armada Logistik " + courier.getName() + " (" + courier.getVehiclePlate() + ")", 
                    "Paket dimuat ke manifest pengiriman: " + manifestId + " [Wilayah " + targetRegion + "]");
        }
    }

    public boolean removeShipment(String trackingNumber) {
        if (trackingNumber == null) return false;
        Shipment target = null;
        for (Shipment s : shipments) {
            if (s.getTrackingNumber().equalsIgnoreCase(trackingNumber.trim())) {
                target = s;
                break;
            }
        }
        if (target != null) {
            shipments.remove(target);
            target.addTrackingUpdate("Armada Logistik " + courier.getName() + " (" + courier.getVehiclePlate() + ")", 
                    "Kargo dikeluarkan dari manifest pengiriman: " + manifestId);
            return true;
        }
        return false;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"manifestId\":\"").append(escapeJson(manifestId)).append("\",");
        sb.append("\"targetRegion\":\"").append(escapeJson(targetRegion)).append("\",");
        sb.append("\"courier\":").append(courier != null ? courier.toJson() : "null").append(",");
        sb.append("\"totalChargeableWeight\":").append(getTotalChargeableWeight()).append(",");
        sb.append("\"totalManifestValue\":").append(getTotalManifestValue()).append(",");
        sb.append("\"shipmentsCount\":").append(shipments.size()).append(",");
        sb.append("\"shipments\":[");
        for (int i = 0; i < shipments.size(); i++) {
            sb.append(shipments.get(i).toJson());
            if (i < shipments.size() - 1) sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    @Override
    public String toString() {
        return String.format("Manifest [%s] | Wilayah: %s | Kurir: %s | Muatan: %d kargo | Total Beban: %.1f / %.1f kg | Nilai Ongkir: Rp %,.2f",
                manifestId, targetRegion, courier.getName(), shipments.size(), getTotalChargeableWeight(), courier.getMaxCapacityKg(), getTotalManifestValue());
    }
}
