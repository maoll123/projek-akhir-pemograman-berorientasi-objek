package com.nusantaracargo.model;

import com.nusantaracargo.exception.InvalidShipmentException;

import java.time.LocalDate;

public class RegularShipment extends Shipment {

    public RegularShipment(String trackingNumber, Customer sender, String receiverName, 
                           String destinationCity, double actualWeightKg, double baseRatePerKg, 
                           int transitHours) throws InvalidShipmentException {
        super(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, transitHours);
    }

    public RegularShipment(String trackingNumber, Customer sender, String receiverName, 
                           String destinationCity, double actualWeightKg, double baseRatePerKg, 
                           int transitHours, LocalDate createdDate) throws InvalidShipmentException {
        super(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, transitHours, createdDate);
    }

    @Override
    public double getChargeableWeight() {
        return getActualWeightKg();
    }

    @Override
    public double calculateTotalCost() {
        return getChargeableWeight() * getBaseRatePerKg();
    }

    @Override
    public String getShipmentType() {
        return "REGULAR";
    }

    @Override
    protected void appendSpecificJsonFields(StringBuilder sb) {
        // Regular tidak memiliki parameter tambahan khusus
    }

    @Override
    public String toCsvRow() {
        Customer c = getSender();
        return String.join(";",
                getShipmentType(),
                getTrackingNumber(),
                c.getCustomerId(),
                c.getName(),
                c.getPhoneNumber(),
                c.getAddress(),
                getReceiverName(),
                getDestinationCity(),
                String.valueOf(getActualWeightKg()),
                String.valueOf(getBaseRatePerKg()),
                String.valueOf(getTransitHours()),
                "-", "-", "-", "-", // Placeholder untuk atribut jenis lain
                serializeLogs(),
                getCreatedDate().toString()
        );
    }
}

