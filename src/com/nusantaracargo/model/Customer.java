package com.nusantaracargo.model;

import com.nusantaracargo.exception.InvalidShipmentException;

public class Customer {
    private String customerId;
    private String name;
    private String phoneNumber;
    private String address;

    public Customer(String customerId, String name, String phoneNumber, String address) throws InvalidShipmentException {
        setCustomerId(customerId);
        setName(name);
        setPhoneNumber(phoneNumber);
        setAddress(address);
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) throws InvalidShipmentException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new InvalidShipmentException("Customer ID tidak boleh kosong.");
        }
        this.customerId = customerId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidShipmentException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidShipmentException("Nama pengirim tidak boleh kosong.");
        }
        this.name = name.trim();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) throws InvalidShipmentException {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new InvalidShipmentException("Nomor telepon pengirim tidak boleh kosong.");
        }
        this.phoneNumber = phoneNumber.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) throws InvalidShipmentException {
        if (address == null || address.trim().isEmpty()) {
            throw new InvalidShipmentException("Alamat tidak boleh kosong.");
        }
        this.address = address.trim();
    }

    public String toJson() {
        return "{\"customerId\":\"" + escapeJson(customerId) + "\"," +
                "\"name\":\"" + escapeJson(name) + "\"," +
                "\"phoneNumber\":\"" + escapeJson(phoneNumber) + "\"," +
                "\"address\":\"" + escapeJson(address) + "\"}";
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
        return name + " (" + customerId + ", " + phoneNumber + ", " + address + ")";
    }
}

