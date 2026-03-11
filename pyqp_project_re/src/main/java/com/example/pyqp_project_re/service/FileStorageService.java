package com.example.pyqp_project_re.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.pyqp_project_re.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {
    
    private final Cloudinary cloudinary;
    
    /**
     * Upload file to Cloudinary
     * @param file MultipartFile to upload
     * @param folder Cloudinary folder (e.g., "notes", "question-papers")
     * @return Map containing url and publicId
     */
   public Map<String, String> uploadFile(MultipartFile file, String folder) {
    try {
        // Determine resource type based on file content type
        String contentType = file.getContentType();
        String resourceType = "auto";
        if (contentType != null && contentType.equals("application/pdf")) {
            resourceType = "raw"; // PDFs must use raw, not image
        }

        Map<?, ?> result = cloudinary.uploader().upload(
            file.getBytes(),
            ObjectUtils.asMap(
                "folder", folder,
                "resource_type", resourceType
            )
        );

        Map<String, String> response = new HashMap<>();
        response.put("url", (String) result.get("secure_url"));
        response.put("publicId", (String) result.get("public_id"));
        return response;

    } catch (IOException e) {
        throw new RuntimeException("Failed to upload file to Cloudinary: " + e.getMessage(), e);
    }
}
    
    /**
     * Delete file from Cloudinary
     * @param publicId Public ID of the file to delete
     */
    public void deleteFile(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            // Log error but don't throw exception
            System.err.println("Failed to delete file from Cloudinary: " + e.getMessage());
        }
    }
    
    /**
     * Validate uploaded file
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }
        
        // Check file size (max 10MB)
        long maxSize = 10 * 1024 * 1024; // 10MB in bytes
        if (file.getSize() > maxSize) {
            throw new BadRequestException("File size exceeds maximum allowed size (10MB)");
        }
        
        // Check file type
        String contentType = file.getContentType();
        if (contentType == null) {
            throw new BadRequestException("Invalid file type");
        }
        
        // Allowed types: PDF, Images, ZIP
        if (!contentType.startsWith("image/") && 
            !contentType.equals("application/pdf") &&
            !contentType.equals("application/zip") &&
            !contentType.equals("application/x-zip-compressed")) {
            throw new BadRequestException("File type not allowed. Allowed types: PDF, Images, ZIP");
        }
    }
    
    /**
     * Get file extension from filename
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
    
    /**
     * Get file type from MultipartFile
     */
    public String getFileType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null) {
            return "UNKNOWN";
        }
        
        if (contentType.equals("application/pdf")) {
            return "PDF";
        } else if (contentType.startsWith("image/")) {
            return "IMAGE";
        } else if (contentType.contains("zip")) {
            return "ZIP";
        }
        
        return "UNKNOWN";
    }
}