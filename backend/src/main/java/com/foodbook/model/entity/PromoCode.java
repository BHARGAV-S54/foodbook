package com.foodbook.model.entity;

import com.foodbook.model.enums.DiscountType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "promo_codes", indexes = {
    @Index(name = "idx_promo_code", columnList = "code", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false)
    private DiscountType discountType;

    @Column(name = "discount_value", nullable = false)
    private Double discountValue;

    @Column(name = "min_order_amount")
    private Double minOrderAmount;

    @Column(name = "max_discount")
    private Double maxDiscount;

    @Column(name = "usage_limit")
    private Integer usageLimit;

    @Column(name = "used_count", nullable = false)
    private Integer usedCount;

    @Column(name = "valid_from")
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;

    @Column(nullable = false)
    private Boolean isActive;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) {
            isActive = true;
        }
        if (usedCount == null) {
            usedCount = 0;
        }
    }

    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        boolean withinDateRange = (validFrom == null || !now.isBefore(validFrom)) &&
                                   (validTo == null || !now.isAfter(validTo));
        boolean withinUsageLimit = usageLimit == null || usedCount < usageLimit;
        return isActive && withinDateRange && withinUsageLimit;
    }

    public Double calculateDiscount(Double orderAmount) {
        if (minOrderAmount != null && orderAmount < minOrderAmount) {
            return 0.0;
        }

        Double discount;
        if (discountType == DiscountType.PERCENTAGE) {
            discount = orderAmount * (discountValue / 100);
        } else {
            discount = discountValue;
        }

        if (maxDiscount != null && discount > maxDiscount) {
            return maxDiscount;
        }

        return discount;
    }
}
