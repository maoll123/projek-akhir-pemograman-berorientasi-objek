package com.nusantaracargo.model;

import com.nusantaracargo.exception.InvalidShipmentException;
import com.nusantaracargo.exception.SpoilageRiskException;

import java.time.LocalDate;

public class ColdChainShipment extends Shipment {
    private double targetTempCelsius;
    private double coolingSurchargePerKg;

    public ColdChainShipment(String trackingNumber, Customer sender, String receiverName, 
                             String destinationCity, double actualWeightKg, double baseRatePerKg, 
                             int transitHours, double targetTempCelsius) throws InvalidShipmentException, SpoilageRiskException {
        this(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, 
             transitHours, targetTempCelsius, 5000.0, LocalDate.now());
    }

    public ColdChainShipment(String trackingNumber, Customer sender, String receiverName, 
                             String destinationCity, double actualWeightKg, double baseRatePerKg, 
                             int transitHours, double targetTempCelsius, double coolingSurchargePerKg) 
                             throws InvalidShipmentException, SpoilageRiskException {
        this(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, 
             transitHours, targetTempCelsius, coolingSurchargePerKg, LocalDate.now());
    }

    public ColdChainShipment(String trackingNumber, Customer sender, String receiverName, 
                             String destinationCity, double actualWeightKg, double baseRatePerKg, 
                             int transitHours, double targetTempCelsius, double coolingSurchargePerKg,
                             LocalDate createdDate) throws InvalidShipmentException, SpoilageRiskException {
        super(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, transitHours, createdDate);
        setTargetTempCelsius(targetTempCelsius);
        setCoolingSurchargePerKg(coolingSurchargePerKg);
        
        // Validasi Aturan Bisnis Cold-Chain: transit > 24 jam berisiko pembusukan/kerusakan produk biologis/makanan
        if (transitHours > 24) {
            throw new SpoilageRiskException("Estimasi waktu transit melebihi batas toleransi rantai pendingin (Cold-Chain).", 
                    transitHours, targetTempCelsius);
        }
    }

    public double getTargetTempCelsius() {
        return targetTempCelsius;
    }

    public void setTargetTempCelsius(double targetTempCelsius) throws InvalidShipmentException {
        if (targetTempCelsius < -25.0 || targetTempCelsius > 8.0) {
            throw new InvalidShipmentException("Suhu target cold-chain harus berada di antara -25.0 C hingga 8.0 C. Diterima: " + targetTempCelsius + " C");
        }
        this.targetTempCelsius = targetTempCelsius;
    }

    public double getCoolingSurchargePerKg() {
        return coolingSurchargePerKg;
    }

    public void setCoolingSurchargePerKg(double coolingSurchargePerKg) throws InvalidShipmentException {
        if (coolingSurchargePerKg < 0) {
            throw new InvalidShipmentException("Biaya tambahan pendingin (cooling surcharge) tidak boleh bernilai negatif.");
        }
        this.coolingSurchargePerKg = coolingSurchargePerKg;
    }

    @Override
    public double getChargeableWeight() {
        return getActualWeightKg();
    }

    @Override
    public double calculateTotalCost() {
        return getActualWeightKg() * (getBaseRatePerKg() + coolingSurchargePerKg);
    }

    @Override
    public String getShipmentType() {
        return "COLD_CHAIN";
    }

    @Override
    protected void appendSpecificJsonFields(StringBuilder sb) {
        sb.append("\"targetTempCelsius\":").append(targetTempCelsius).append(",");
        sb.append("\"coolingSurchargePerKg\":").append(coolingSurchargePerKg).append(",");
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
                String.valueOf(targetTempCelsius),
                String.valueOf(coolingSurchargePerKg),
                "-", "-", // Placeholder
                serializeLogs(),
                getCreatedDate().toString()
        );
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" [Suhu: %.1f C, Surcharge Pendingin: Rp %,.0f/kg]", 
                targetTempCelsius, coolingSurchargePerKg);
    }
}

