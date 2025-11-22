package com.taro5453.service;

import com.taro5453.repository.ItemRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path FOLDER_PATH;
    public FileStorageService(ItemRepository itemRepository) {
        this.FOLDER_PATH = Paths.get("uploads/images").toAbsolutePath().normalize();
        // Create folder if it doesn't exist
        try {
            Files.createDirectories(FOLDER_PATH);
        } catch (IOException e) {
            throw new RuntimeException("Create folder failed", e);
        }
    }
    public String upload(MultipartFile file) {
        try {
            if (file.isEmpty()) throw new RuntimeException("Empty file");
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            // Prevent replacing files with same name
            String fileName = UUID.randomUUID().toString() + extension;
            // Copy file to the folder
            Path location = FOLDER_PATH.resolve(fileName);
            Files.copy(file.getInputStream(), location, StandardCopyOption.REPLACE_EXISTING);
            return fileName;

        } catch (Exception e) {
            throw new RuntimeException("Upload failed", e);
        }
    }
    public Resource loadFile(String fileName) {
        try {
            Path filePath = FOLDER_PATH.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            }
            else throw new RuntimeException("File not found: " + fileName);
        }
        catch (Exception e) {
            throw new RuntimeException("Load file failed", e);
        }
    }
    public boolean delete(String fileName) {
        try {
            Path filePath = FOLDER_PATH.resolve(fileName).normalize();
            return Files.deleteIfExists(filePath);
        }
        catch (Exception e) {
            throw new RuntimeException("Delete file failed", e);
        }
    }
}
