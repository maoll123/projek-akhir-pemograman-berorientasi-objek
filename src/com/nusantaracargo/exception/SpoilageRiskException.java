package com.nusantaracargo.exception;

public class SpoilageRiskException extends Exception {
    private final int transitHours;
    private final double targetTempCelsius;

    public SpoilageRiskException(String message, int transitHours, double targetTempCelsius) {
        super(String.format("%s (Estimasi Transit: %d jam, Suhu Target: %.1f C, Maksimal Toleransi Cold-Chain: 24 jam)", 
                message, transitHours, targetTempCelsius));
        this.transitHours = transitHours;
        this.targetTempCelsius = targetTempCelsius;
    }

    public int getTransitHours() {
        return transitHours;
    }

    public double getTargetTempCelsius() {
        return targetTempCelsius;
    }
}

