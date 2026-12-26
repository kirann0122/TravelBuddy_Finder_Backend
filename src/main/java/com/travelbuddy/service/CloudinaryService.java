package com.travelbuddy.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.travelbuddy.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/** Uploads images to Cloudinary and returns the public URL. */
@Service
@Slf4j
public class CloudinaryService {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    public record UploadResult(String url, String publicId) {
    }

    private final Cloudinary cloudinary;
    private final String rootFolder;
    private final boolean configured;

    public CloudinaryService(Cloudinary cloudinary,
                             @Value("${cloudinary.folder:travel-buddy}") String rootFolder,
                             @Value("${cloudinary.cloud-name:}") String cloudName,
                             @Value("${cloudinary.api-key:}") String apiKey,
                             @Value("${cloudinary.api-secret:}") String apiSecret) {
        this.cloudinary = cloudinary;
        this.rootFolder = rootFolder;
        this.configured = !cloudName.isBlank() && !apiKey.isBlank() && !apiSecret.isBlank();
        if (!configured) {
            log.warn("Cloudinary is NOT configured - image uploads will be rejected until you set "
                    + "CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY and CLOUDINARY_API_SECRET.");
        }
    }

    /** @param subFolder e.g. "trips", "avatars", "covers" */
    public UploadResult upload(MultipartFile file, String subFolder) {
        validate(file);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", rootFolder + "/" + subFolder,
                    "resource_type", "image"));
            return new UploadResult((String) result.get("secure_url"), (String) result.get("public_id"));
        } catch (IOException ex) {
            log.error("Cloudinary upload failed", ex);
            throw ApiException.badRequest("Could not upload the image. Please try again.");
        } catch (RuntimeException ex) {
            log.error("Cloudinary upload failed", ex);
            throw ApiException.unavailable("Image service rejected the upload. Check your Cloudinary settings.");
        }
    }

    /** Deletes an image; failures are only logged because they must never break the main request. */
    public void delete(String publicId) {
        if (publicId == null || publicId.isBlank() || !configured) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception ex) {
            log.warn("Could not delete Cloudinary image {}: {}", publicId, ex.getMessage());
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Please choose an image");
        }
        if (file.getContentType() == null || !ALLOWED_TYPES.contains(file.getContentType())) {
            throw ApiException.badRequest("Only JPG, PNG, WEBP or GIF images are allowed");
        }
        if (file.getSize() > MAX_BYTES) {
            throw ApiException.badRequest("Image must be smaller than 5 MB");
        }
        if (!configured) {
            throw ApiException.unavailable("Image upload is not configured. Set the CLOUDINARY_CLOUD_NAME, "
                    + "CLOUDINARY_API_KEY and CLOUDINARY_API_SECRET environment variables.");
        }
    }
}
