package com.nusantaracargo.model;

import com.nusantaracargo.exception.InvalidShipmentException;

import java.time.LocalDate;

public class CargoVolumeShipment extends Shipment {
    private double lengthCm;
    private double widthCm;
    private double heightCm;
    private double palletHandlingFee;

    public CargoVolumeShipment(String trackingNumber, Customer sender, String receiverName, 
                               String destinationCity, double actualWeightKg, double baseRatePerKg, 
                               int transitHours, double lengthCm, double widthCm, double heightCm) throws InvalidShipmentException {
        this(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, 
             transitHours, lengthCm, widthCm, heightCm, 25000.0, LocalDate.now());
    }

    public CargoVolumeShipment(String trackingNumber, Customer sender, String receiverName, 
                               String destinationCity, double actualWeightKg, double baseRatePerKg, 
                               int transitHours, double lengthCm, double widthCm, double heightCm, 
                               double palletHandlingFee) throws InvalidShipmentException {
        this(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, 
             transitHours, lengthCm, widthCm, heightCm, palletHandlingFee, LocalDate.now());
    }

    public CargoVolumeShipment(String trackingNumber, Customer sender, String receiverName, 
                               String destinationCity, double actualWeightKg, double baseRatePerKg, 
                               int transitHours, double lengthCm, double widthCm, double heightCm, 
                               double palletHandlingFee, LocalDate createdDate) throws InvalidShipmentException {
        super(trackingNumber, sender, receiverName, destinationCity, actualWeightKg, baseRatePerKg, transitHours, createdDate);
        setDimensions(lengthCm, widthCm, heightCm);
        setPalletHandlingFee(palletHandlingFee);
    }

    public void setDimensions(double lengthCm, double widthCm, double heightCm) throws InvalidShipmentException {
        if (lengthCm <= 0 || widthCm <= 0 || heightCm <= 0) {
            throw new InvalidShipmentException("Dimensi kargo (Panjang, Lebar, Tinggi) harus bernilai lebih dari 0 cm.");
        }
        this.lengthCm = lengthCm;
        this.widthCm = widthCm;
        this.heightCm = heightCm;
    }

    public double getLengthCm() {
        return lengthCm;
    }

    public double getWidthCm() {
        return widthCm;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public double getPalletHandlingFee() {
        return palletHandlingFee;
    }

    public void setPalletHandlingFee(double palletHandlingFee) throws InvalidShipmentException {
        if (palletHandlingFee < 0) {
            throw new InvalidShipmentException("Biaya handling pallet tidak boleh bernilai negatif.");
        }
        this.palletHandlingFee = palletHandlingFee;
    }

    public double getVolumetricWeight() {
        return (lengthCm * widthCm * heightCm) / 6000.0;
    }

    @Override
    public double getChargeableWeight() {
        return Math.max(getActualWeightKg(), getVolumetricWeight());
    }

    @Override
    public double calculateTotalCost() {
        return (getChargeableWeight() * getBaseRatePerKg()) + palletHandlingFee;
    }

    @Override
    public String getShipmentType() {
        return "CARGO_VOLUME";
    }

    @Override
    protected void appendSpecificJsonFields(StringBuilder sb) {
        sb.append("\"lengthCm\":").append(lengthCm).append(",");
        sb.append("\"widthCm\":").append(widthCm).append(",");
        sb.append("\"heightCm\":").append(heightCm).append(",");
        sb.append("\"volumetricWeight\":").append(getVolumetricWeight()).append(",");
        sb.append("\"palletHandlingFee\":").append(palletHandlingFee).append(",");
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
                String.valueOf(lengthCm),
                String.valueOf(widthCm),
                String.valueOf(heightCm),
                String.valueOf(palletHandlingFee),
                serializeLogs(),
                getCreatedDate().toString()
        );
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" [Dimensi: %.0fx%.0fx%.0f cm, Volumetrik: %.1f kg, Biaya Pallet: Rp %,.0f]", 
                lengthCm, widthCm, heightCm, getVolumetricWeight(), palletHandlingFee);
    }
}

