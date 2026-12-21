package com.equiprent.user;

import com.equiprent.common.exception.BadRequestException;
import com.equiprent.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Component
public class AvatarStorage {
    private final Path directory;
    public AvatarStorage(@Value("${equiprent.auth.avatar-directory:./.equiprent-avatars}") String directory) {
        this.directory=Path.of(directory).toAbsolutePath().normalize();
    }
    public String save(MultipartFile file) {
        if (file.isEmpty() || file.getSize()>2_097_152L)
            throw invalid();
        try (var input=file.getInputStream(); ImageInputStream imageInput=ImageIO.createImageInputStream(input)) {
            if(imageInput==null) throw invalid();
            var readers=ImageIO.getImageReaders(imageInput);
            if(!readers.hasNext()) throw invalid();
            ImageReader reader=readers.next();
            try {
                reader.setInput(imageInput,true,true);
                String format=reader.getFormatName();
                if (!format.equalsIgnoreCase("png") && !format.equalsIgnoreCase("jpeg")) throw invalid();
                int width=reader.getWidth(0),height=reader.getHeight(0);
                if(width<1||height<1||width>2048||height>2048) throw invalid();
                var image=reader.read(0);
                Files.createDirectories(directory);
                Path target=directory.resolve(UUID.randomUUID()+".png");
                if (!ImageIO.write(image,"png",target.toFile())) throw new IllegalStateException("Avatar writer unavailable.");
                return "/api/v1/users/avatars/"+target.getFileName();
            } finally { reader.dispose(); }
        } catch (IOException ex) {
            throw invalid();
        }
    }
    public Resource read(String name) {
        if (!name.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.png")) throw missing();
        Path path=directory.resolve(name).normalize();
        if (!path.startsWith(directory)||!Files.isRegularFile(path)||Files.isSymbolicLink(path)) throw missing();
        return new FileSystemResource(path);
    }
    private static BadRequestException invalid() { return new BadRequestException("Upload a PNG or JPEG up to 2 MB and 2048 x 2048 pixels."); }
    private static ResourceNotFoundException missing() { return new ResourceNotFoundException("Avatar not found."); }
}
