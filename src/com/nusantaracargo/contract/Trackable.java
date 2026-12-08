package com.nusantaracargo.contract;

public interface Trackable {
    void addTrackingUpdate(String location, String status);
    String getTrackingHistory();
}

