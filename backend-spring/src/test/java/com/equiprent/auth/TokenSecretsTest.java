package com.equiprent.auth;

import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.security.SecureRandom;

class TokenSecretsTest {
    @Test void tokensAreHighEntropyAndStoredAsHashes() {
        byte[] key=new byte[32];
        new SecureRandom().nextBytes(key);
        TokenSecrets secrets=new TokenSecrets(new SecretKeySpec(key,"HmacSHA256"));
        String raw=secrets.randomToken();
        assertEquals(43,raw.length());
        assertEquals(64,secrets.hash(raw).length());
        assertNotEquals(raw,secrets.hash(raw));
        assertNotEquals(raw,secrets.randomToken());
        assertTrue(secrets.otp().matches("[0-9]{6}"));
        assertNotEquals(secrets.otpHash(1,"+919876543210","123456"),
                secrets.otpHash(2,"+919876543210","123456"));
    }
}
