package com.nusantaracargo.model;

import com.nusantaracargo.exception.InvalidShipmentException;

public class Courier {
    private String courierId;
    private String name;
    private String vehiclePlate;
    private double maxCapacityKg;

    public Courier(String courierId, String name, String vehiclePlate, double maxCapacityKg) throws InvalidShipmentException {
        setCourierId(courierId);
        setName(name);
        setVehiclePlate(vehiclePlate);
        setMaxCapacityKg(maxCapacityKg);
    }

    public String getCourierId() {
        return courierId;
    }

    public void setCourierId(String courierId) throws InvalidShipmentException {
        if (courierId == null || courierId.trim().isEmpty()) {
            throw new InvalidShipmentException("Courier ID tidak boleh kosong.");
        }
        this.courierId = courierId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidShipmentException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidShipmentException("Nama kurir tidak boleh kosong.");
        }
        this.name = name.trim();
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public void setVehiclePlate(String vehiclePlate) throws InvalidShipmentException {
        if (vehiclePlate == null || vehiclePlate.trim().isEmpty()) {
            throw new InvalidShipmentException("Nomor pelat kendaraan tidak boleh kosong.");
        }
        this.vehiclePlate = vehiclePlate.trim();
    }

    public double getMaxCapacityKg() {
        return maxCapacityKg;
    }

    public void setMaxCapacityKg(double maxCapacityKg) throws InvalidShipmentException {
        if (maxCapacityKg <= 0) {
            throw new InvalidShipmentException("Kapasitas maksimal armada kurir harus lebih besar dari 0 kg.");
        }
        this.maxCapacityKg = maxCapacityKg;
    }

    public String toJson() {
        return "{\"courierId\":\"" + escapeJson(courierId) + "\"," +
                "\"name\":\"" + escapeJson(name) + "\"," +
                "\"vehiclePlate\":\"" + escapeJson(vehiclePlate) + "\"," +
                "\"maxCapacityKg\":" + maxCapacityKg + "}";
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
        return String.format("%s - %s [Plat: %s, Maks: %.1f kg]", courierId, name, vehiclePlate, maxCapacityKg);
    }
}

