package com.nusantaracargo.exception;

/**
 * Exception yang dilempar ketika kota tujuan paket tidak sesuai dengan
 * wilayah rute pengiriman yang ditentukan pada DeliveryManifest kurir.
 * Menerapkan Zone-Based Manifest Routing.
 */
public class RouteMismatchException extends Exception {
    private final String destinationCity;
    private final String targetRegion;

    public RouteMismatchException(String destinationCity, String targetRegion) {
        super(String.format("Gagal Muat! Paket tujuan %s tidak dapat digabung ke Manifest khusus wilayah %s",
                destinationCity, targetRegion));
        this.destinationCity = destinationCity;
        this.targetRegion = targetRegion;
    }

    public RouteMismatchException(String message) {
        super(message);
        this.destinationCity = "";
        this.targetRegion = "";
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public String getTargetRegion() {
        return targetRegion;
    }
}
