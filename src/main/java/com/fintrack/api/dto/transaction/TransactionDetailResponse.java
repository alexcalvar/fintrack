package com.fintrack.api.dto.transaction;

import com.fintrack.domain.model.image.ImageUpload;
import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.model.transaction.TransactionSource;
import com.fintrack.domain.model.transaction.TransactionStatus;
import com.fintrack.domain.model.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TransactionDetailResponse(
        Long id,
        LocalDate date,
        BigDecimal amount,
        String description,
        String category,
        TransactionType type,
        TransactionStatus status,
        TransactionSource source,
        LocalDateTime createdAt,
        ImageInfo image
) {

    public record ImageInfo(Long id, String filename, String aiProvider, LocalDateTime processedAt) {

        static ImageInfo from(ImageUpload u) {
            return new ImageInfo(u.getId(), u.getFilename(), u.getAiProvider(), u.getProcessedAt());
        }
    }

    public static TransactionDetailResponse from(Transaction t) {
        return new TransactionDetailResponse(
                t.getId(),
                t.getDate(),
                t.getAmount(),
                t.getDescription(),
                t.getCategory() != null ? t.getCategory().getName() : null,
                t.getType(),
                t.getStatus(),
                t.getSource(),
                t.getCreatedAt(),
                t.getImageUpload() != null ? ImageInfo.from(t.getImageUpload()) : null);
    }
}