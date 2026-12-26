package com.metropulse.model;

import com.metropulse.model.enums.WalletTxType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallet_transactions")
public class WalletTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "smart_card_id", nullable = false)
    private MetroSmartCard smartCard;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WalletTxType txType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amountInr;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal balanceAfterInr;

    @Column(nullable = false, length = 200)
    private String description;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public WalletTransaction() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MetroSmartCard getSmartCard() { return smartCard; }
    public void setSmartCard(MetroSmartCard smartCard) { this.smartCard = smartCard; }

    public WalletTxType getTxType() { return txType; }
    public void setTxType(WalletTxType txType) { this.txType = txType; }

    public BigDecimal getAmountInr() { return amountInr; }
    public void setAmountInr(BigDecimal amountInr) { this.amountInr = amountInr; }

    public BigDecimal getBalanceAfterInr() { return balanceAfterInr; }
    public void setBalanceAfterInr(BigDecimal balanceAfterInr) { this.balanceAfterInr = balanceAfterInr; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
