package com.equiprent.auth;

public interface VerificationDelivery {
    void deliver(String purpose,String destination,String secret);
}
