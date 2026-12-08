package com.nusantaracargo.exception;

public class OvercapacityException extends Exception {
    private final double attemptedWeight;
    private final double maxCapacity;

    public OvercapacityException(String message, double attemptedWeight, double maxCapacity) {
        super(String.format("%s (Total Beban: %.2f kg, Kapasitas Maksimal: %.2f kg)", message, attemptedWeight, maxCapacity));
        this.attemptedWeight = attemptedWeight;
        this.maxCapacity = maxCapacity;
    }

    public double getAttemptedWeight() {
        return attemptedWeight;
    }

    public double getMaxCapacity() {
        return maxCapacity;
    }
}

