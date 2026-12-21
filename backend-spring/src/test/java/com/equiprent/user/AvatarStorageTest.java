package com.equiprent.user;
import com.equiprent.common.exception.BadRequestException;
import com.equiprent.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
class AvatarStorageTest {
    @TempDir Path temporary;
    @Test void acceptsRealPngAndDiscardsOriginalFilename() throws Exception {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(32,32,BufferedImage.TYPE_INT_RGB),"png",bytes);
        var storage=new AvatarStorage(temporary.toString());
        String url=storage.save(new MockMultipartFile("file","../../unsafe.png","image/png",bytes.toByteArray()));
        assertTrue(url.startsWith("/api/v1/users/avatars/"));
        assertTrue(storage.read(url.substring(url.lastIndexOf('/')+1)).exists());
        assertThrows(ResourceNotFoundException.class,()->storage.read("../outside.png"));
    }
    @Test void rejectsFakeImage() {
        var storage=new AvatarStorage(temporary.toString());
        assertThrows(BadRequestException.class,()->storage.save(new MockMultipartFile("file","fake.png","image/png",new byte[]{1,2,3})));
    }
}
