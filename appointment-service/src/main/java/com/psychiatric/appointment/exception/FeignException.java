package com.psychiatric.appointment.exception;

public class FeignException extends RuntimeException {
    private final int status;
    private final String serviceName;

    public FeignException(String serviceName, int status, String message) {
        super(message);
        this.serviceName = serviceName;
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public String getServiceName() {
        return serviceName;
    }
}

