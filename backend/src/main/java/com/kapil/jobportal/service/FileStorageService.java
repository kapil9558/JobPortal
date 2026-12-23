package com.kapil.jobportal.service;

import com.kapil.jobportal.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_BYTES = 2L * 1024 * 1024;
    private final Path dir;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
    }

    /** Validates a PDF and stores it under a random name. Returns the stored file name. */
    public String saveResume(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Resume file is required");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Max file size is 2 MB");
        }
        // Check real content (PDF files start with "%PDF"), not just the extension
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(4);
            if (!new String(head, StandardCharsets.US_ASCII).equals("%PDF")) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Only PDF files are allowed");
            }
        }
        // Never use the user's file name: it could contain ../ (path traversal)
        String stored = UUID.randomUUID() + ".pdf";
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dir.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        }
        return stored;
    }

    public Path load(String storedName) {
        Path p = dir.resolve(storedName).normalize();
        if (!p.startsWith(dir)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file path");
        }
        return p;
    }

    public void delete(String storedName) {
        try {
            Files.deleteIfExists(load(storedName));
        } catch (IOException ignored) {
            // best effort clean-up
        }
    }
}
