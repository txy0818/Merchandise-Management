package com.kuaishou.merchandise.storage;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {
    private static final long MAX_SIZE = 2 * 1024 * 1024;
    private static final Map<String, String> IMAGE_EXTENSIONS = Map.of(
            "image/png", ".png",
            "image/jpeg", ".jpg",
            "image/gif", ".gif");
    private final Path dir = Path.of("data", "uploads");

    @PostMapping
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        String extension = IMAGE_EXTENSIONS.get(file.getContentType());
        if (file.isEmpty() || file.getSize() > MAX_SIZE || extension == null
                || ImageIO.read(file.getInputStream()) == null) {
            throw new UploadException("请上传不超过 2MB 的 PNG、JPG 或 GIF 图片");
        }
        Files.createDirectories(dir);
        String name = UUID.randomUUID() + extension;
        Files.copy(file.getInputStream(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        return Map.of("url", "/uploads/" + name);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    static class UploadException extends RuntimeException {
        UploadException(String msg) {
            super(msg);
        }
    }
}
