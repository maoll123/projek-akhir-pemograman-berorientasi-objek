package com.nusantaracargo.repository;

import com.nusantaracargo.exception.InvalidShipmentException;
import com.nusantaracargo.model.Courier;
import com.nusantaracargo.model.DeliveryManifest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ManifestRepository {
    private final List<DeliveryManifest> manifests;
    private final List<Courier> couriers;

    public ManifestRepository() {
        this.manifests = new ArrayList<>();
        this.couriers = new ArrayList<>();
        initializeDefaultCouriers();
    }

    private void initializeDefaultCouriers() {
        try {
            // Armada kurir van & truk kargo
            Courier k1 = new Courier("KUR-01", "Joko Susilo", "L 8421 AB", 75.0); // Van kecil Surabaya (75 kg)
            Courier k2 = new Courier("KUR-02", "Budi Santoso", "W 9912 TKG", 100.0); // Pick-up kargo Gresik (100 kg)
            Courier k3 = new Courier("KUR-03", "Dedi Kurniawan", "D 4455 BOX", 500.0); // Blind Van Box (500 kg)
            Courier k4 = new Courier("KUR-04", "Siti Rahmawati", "W 7788 TRK", 1000.0); // Truk Engkel Kargo (1000 kg)

            couriers.add(k1);
            couriers.add(k2);
            couriers.add(k3);
            couriers.add(k4);

            // Manifest demo awal terpisah per wilayah (Zone-Based Routing)
            DeliveryManifest mSub = new DeliveryManifest("MNF-SUB-01", k1, "Surabaya");
            DeliveryManifest mGrs = new DeliveryManifest("MNF-GRS-01", k2, "Gresik");
            manifests.add(mSub);
            manifests.add(mGrs);
        } catch (InvalidShipmentException e) {
            System.err.println("Gagal inisialisasi kurir: " + e.getMessage());
        }
    }

    public synchronized void addCourier(Courier courier) throws InvalidShipmentException {
        if (courier == null) throw new InvalidShipmentException("Kurir tidak boleh null.");
        if (findCourierById(courier.getCourierId()).isPresent()) {
            throw new InvalidShipmentException("Kurir dengan ID " + courier.getCourierId() + " sudah terdaftar.");
        }
        couriers.add(courier);
    }

    public synchronized List<Courier> getAllCouriers() {
        return Collections.unmodifiableList(couriers);
    }

    public synchronized Optional<Courier> findCourierById(String courierId) {
        if (courierId == null) return Optional.empty();
        return couriers.stream()
                .filter(c -> c.getCourierId().equalsIgnoreCase(courierId.trim()))
                .findFirst();
    }

    public synchronized void addManifest(DeliveryManifest manifest) throws InvalidShipmentException {
        if (manifest == null) throw new InvalidShipmentException("Manifest tidak boleh null.");
        if (findManifestById(manifest.getManifestId()).isPresent()) {
            throw new InvalidShipmentException("Manifest dengan ID " + manifest.getManifestId() + " sudah ada.");
        }
        manifests.add(manifest);
    }

    public synchronized List<DeliveryManifest> getAllManifests() {
        return Collections.unmodifiableList(manifests);
    }

    public synchronized Optional<DeliveryManifest> findManifestById(String manifestId) {
        if (manifestId == null) return Optional.empty();
        return manifests.stream()
                .filter(m -> m.getManifestId().equalsIgnoreCase(manifestId.trim()))
                .findFirst();
    }
}

