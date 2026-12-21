package com.equiprent.auth;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

// DATETIME columns contain UTC local date-time values (no implicit JVM timezone conversion).
final class SqlTime {
    private SqlTime() {}
    static LocalDateTime utc(Instant value) { return LocalDateTime.ofInstant(value,ZoneOffset.UTC); }
    static Instant instant(LocalDateTime value) { return value.toInstant(ZoneOffset.UTC); }
}
