package com.equiprent.security;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthRateLimitFilterTest {
    @Test void limitsRequestsByClientAddress() {
        var filter=new AuthRateLimitFilter(Clock.fixed(Instant.EPOCH,ZoneOffset.UTC),JsonMapper.builder().build(),true,2);
        assertTrue(filter.allow("192.0.2.1"));
        assertTrue(filter.allow("192.0.2.1"));
        assertFalse(filter.allow("192.0.2.1"));
        assertTrue(filter.allow("192.0.2.2"));
    }
}
