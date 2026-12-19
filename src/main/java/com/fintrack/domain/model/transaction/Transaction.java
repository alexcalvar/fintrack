package com.fintrack.domain.model.transaction;

import com.fintrack.domain.model.category.Category;
import com.fintrack.domain.model.image.ImageUpload;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(name = "transaction_date", nullable = false)
    private LocalDate date;

    // Siempre positivo. El signo lo da el campo "type".
    @Setter
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Setter
    @Column(nullable = false, length = 255)
    private String description;

    // Nullable: una transacción PENDING_REVIEW puede no tener categoría aún.
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionType type;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionSource source;

    // Null si la transacción se añadió manualmente.
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_upload_id")
    private ImageUpload imageUpload;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Transaction(LocalDate date, BigDecimal amount, String description,
                       TransactionType type, TransactionSource source) {
        this.date = date;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.source = source;
        this.status = TransactionStatus.CONFIRMED;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}