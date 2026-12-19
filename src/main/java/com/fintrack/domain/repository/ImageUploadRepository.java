package com.fintrack.domain.repository;

import com.fintrack.domain.model.image.ImageUpload;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageUploadRepository extends JpaRepository<ImageUpload, Long> {
}