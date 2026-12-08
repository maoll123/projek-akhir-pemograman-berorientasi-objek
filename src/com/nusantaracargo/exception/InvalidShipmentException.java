package com.nusantaracargo.exception;

public class InvalidShipmentException extends Exception {
    public InvalidShipmentException(String message) {
        super(message);
    }

    public InvalidShipmentException(String message, Throwable cause) {
        super(message, cause);
    }
}

