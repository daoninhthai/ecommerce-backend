package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.entity.ProductImage;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.ProductImageRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class ImageService {

    private final ProductImageRepository productImageRepository;
    private final Path uploadDir;

    public ImageService(ProductImageRepository productImageRepository,
                        @Value("${app.upload.dir:./uploads}") String uploadPath) {
        this.productImageRepository = productImageRepository;
        this.uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
            Files.createDirectories(this.uploadDir.resolve("thumbnails"));
        } catch (IOException e) {
            log.error("Could not create upload directory", e);
        }
    }

    @Transactional
    public ProductImage upload(MultipartFile file, Long productId) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("Only image files are allowed");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : ".jpg";
        String fileName = UUID.randomUUID() + extension;

        try {
            Path targetPath = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // Generate thumbnail
            String thumbnailName = "thumb_" + fileName;
            Path thumbnailPath = uploadDir.resolve("thumbnails").resolve(thumbnailName);
            Files.copy(file.getInputStream(), thumbnailPath, StandardCopyOption.REPLACE_EXISTING);

            ProductImage image = ProductImage.builder()
                    .fileName(fileName)
                    .filePath(targetPath.toString())
                    .thumbnailPath(thumbnailPath.toString())
                    .contentType(contentType)
                    .fileSize(file.getSize())
                    .build();

            ProductImage saved = productImageRepository.save(image);
            log.info("Uploaded image: {} for product {}", fileName, productId);
            return saved;

        } catch (IOException e) {
            throw new BadRequestException("Failed to upload file: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<ProductImage> getProductImages(Long productId) {
        return productImageRepository.findByProductIdOrderBySortOrder(productId);
    }

    @Transactional
    public void deleteImage(Long imageId) {
        ProductImage image = productImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image", "id", imageId));

        try {
            Files.deleteIfExists(Paths.get(image.getFilePath()));
            if (image.getThumbnailPath() != null) {
                Files.deleteIfExists(Paths.get(image.getThumbnailPath()));
            }
        } catch (IOException e) {
            log.error("Failed to delete image file: {}", image.getFilePath(), e);
        }

        productImageRepository.delete(image);
        log.info("Deleted image: {}", imageId);
    }

    public String generateThumbnail(String originalPath) {
        // In production, use a library like Thumbnailator or ImageIO
        return originalPath.replace("uploads/", "uploads/thumbnails/thumb_");
    }
}
