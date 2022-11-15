package com.daoninhthai.ecommerce.controller;

import com.daoninhthai.ecommerce.dto.ApiResponse;
import com.daoninhthai.ecommerce.entity.ProductImage;
import com.daoninhthai.ecommerce.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<Map<String, Object>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long productId) {
        ProductImage image = imageService.upload(file, productId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "id", image.getId(),
                        "fileName", image.getFileName(),
                        "filePath", image.getFilePath(),
                        "thumbnailPath", image.getThumbnailPath() != null ? image.getThumbnailPath() : "",
                        "size", image.getFileSize()
                ));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductImage>> getProductImages(@PathVariable Long productId) {
        return ResponseEntity.ok(imageService.getProductImages(productId));
    }

    @DeleteMapping("/{imageId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<ApiResponse> deleteImage(@PathVariable Long imageId) {
        imageService.deleteImage(imageId);
        return ResponseEntity.ok(ApiResponse.success("Image deleted"));
    }
}
