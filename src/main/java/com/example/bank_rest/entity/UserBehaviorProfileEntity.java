package com.example.bank_rest.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.proxy.HibernateProxy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "user_behavior_profiles")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Builder
@AllArgsConstructor
public class UserBehaviorProfileEntity {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false, unique = true)
    @ToString.Exclude
    private Card card;

    // Частые получатели (card_to из transfers)
    @ElementCollection
    @CollectionTable(
            name = "frequent_recipients",
            joinColumns = @JoinColumn(name = "profile_id")
    )
    @Column(name = "recipient_card_id")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    private Set<Long> frequentRecipients = new HashSet<>();

    // Статистика по переводам
    @Column(name = "total_transfers_count")
    private Integer totalTransfersCount = 0;

    @Column(name = "successful_transfers_count")
    private Integer successfulTransfersCount = 0;

    @Column(name = "avg_transfer_amount", precision = 15, scale = 2)
    private BigDecimal avgTransferAmount = BigDecimal.ZERO;

    @Column(name = "max_transfer_amount", precision = 15, scale = 2)
    private BigDecimal maxTransferAmount = BigDecimal.ZERO;

    @Column(name = "total_transferred_amount", precision = 15, scale = 2)
    private BigDecimal totalTransferredAmount = BigDecimal.ZERO;

    // Временные паттерны
    @ElementCollection
    @CollectionTable(
            name = "preferred_transfer_hours",
            joinColumns = @JoinColumn(name = "profile_id")
    )
    @Column(name = "hour")
    private Set<Integer> preferredTransferHours = new HashSet<>();

    // Риск-профиль
    @Column(name = "fraud_risk_score")
    private Integer fraudRiskScore = 0;

    @Column(name = "last_risk_assessment")
    private LocalDateTime lastRiskAssessment;

    @Column(name = "is_high_risk")
    private Boolean isHighRisk = false;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Бизнес-методы
    public void addTransferToProfile(Transfer transfer, boolean success) {
        this.totalTransfersCount++;
        if (success) {
            this.successfulTransfersCount++;
            this.totalTransferredAmount = this.totalTransferredAmount.add(transfer.getAmount());

            // Обновляем среднюю сумму
            if (successfulTransfersCount > 0) {
                this.avgTransferAmount = this.totalTransferredAmount
                        .divide(BigDecimal.valueOf(successfulTransfersCount), 2, BigDecimal.ROUND_HALF_UP);
            }

            // Обновляем максимальную сумму
            if (transfer.getAmount().compareTo(this.maxTransferAmount) > 0) {
                this.maxTransferAmount = transfer.getAmount();
            }

            // Добавляем получателя в частые
            if (transfer.getCard_to() != null) {
                this.frequentRecipients.add(transfer.getCard_to().getId());
            }

            // Добавляем час операции в предпочтительные
            if (transfer.getCreated_at() != null) {
                this.preferredTransferHours.add(transfer.getCreated_at().getHour());
            }
        }
    }

    public void updateRiskScore(Integer score) {
        this.fraudRiskScore = score;
        this.isHighRisk = score >= 40; // MEDIUM и HIGH risk
        this.lastRiskAssessment = LocalDateTime.now();
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy proxy ?
                proxy.getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy proxy ?
                proxy.getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        UserBehaviorProfileEntity that = (UserBehaviorProfileEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy proxy ?
                proxy.getHibernateLazyInitializer().getPersistentClass().hashCode() :
                getClass().hashCode();
    }
}