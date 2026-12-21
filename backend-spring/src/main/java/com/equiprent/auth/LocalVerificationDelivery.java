package com.equiprent.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;
import com.equiprent.common.exception.BadRequestException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.io.IOException;
import java.util.UUID;

@Component
public class LocalVerificationDelivery implements VerificationDelivery {
    private final Environment environment;
    private final boolean enabled;
    private final Path directory;
    public LocalVerificationDelivery(Environment environment,
            @Value("${equiprent.auth.demo-delivery:false}") boolean enabled,
            @Value("${equiprent.auth.inbox-directory:./.equiprent-demo}") String directory) {
        this.environment=environment;this.enabled=enabled;this.directory=Path.of(directory).toAbsolutePath().normalize();
    }
    @Override public void deliver(String purpose,String destination,String secret) {
        // Local demonstration only; no API or logger exposes this inbox.
        if (!enabled || !environment.acceptsProfiles(Profiles.of("dev","test")))
            throw new BadRequestException("Verification delivery is not configured.");
        try {
            Files.createDirectories(directory);
            Files.writeString(directory.resolve(UUID.randomUUID()+".txt"),
                    "Purpose: "+purpose+"\nDestination: "+destination+"\nCode or token: "+secret+"\n",
                    StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
        } catch (IOException ex) {
            throw new IllegalStateException("Verification delivery failed.");
        }
    }
}
