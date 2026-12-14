package com.fintrack.domain.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "image_upload")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ImageUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String filename;

    @Column(name = "ai_provider", nullable = false, length = 50)
    private String aiProvider;

    @Setter
    @Column(name = "raw_response", columnDefinition = "TEXT")
    private String rawResponse;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ImageUploadStatus status;

    public ImageUpload(String filename, String aiProvider, ImageUploadStatus status) {
        this.filename = filename;
        this.aiProvider = aiProvider;
        this.status = status;
    }

    @PrePersist
    void onCreate() {
        if (processedAt == null) {
            processedAt = LocalDateTime.now();
        }
    }
}