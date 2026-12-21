package com.equiprent.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

@Component
public class TokenSecrets {
    private final SecureRandom random = new SecureRandom();
    private final SecretKey challengeKey;

    public TokenSecrets(SecretKey jwtSigningKey) {
        challengeKey = new SecretKeySpec(hmac(jwtSigningKey, "equiprent:challenge-key:v1"), "HmacSHA256");
    }
    public String randomToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    public String otp() { return String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000)); }
    public String hash(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable");
        }
    }
    public String otpHash(long userId, String phone, String raw) {
        return HexFormat.of().formatHex(hmac(challengeKey, "phone:" + userId + ":" + phone + ":" + raw));
    }
    public boolean matches(String first, String second) {
        return MessageDigest.isEqual(first.getBytes(StandardCharsets.US_ASCII), second.getBytes(StandardCharsets.US_ASCII));
    }
    private static byte[] hmac(SecretKey key, String value) {
        try {
            Mac mac=Mac.getInstance("HmacSHA256");
            mac.init(key);
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (java.security.GeneralSecurityException ex) {
            throw new IllegalStateException("HMAC unavailable");
        }
    }
}
