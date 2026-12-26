package com.metropulse.model;

import com.metropulse.model.enums.CardStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "metro_smart_cards")
public class MetroSmartCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String cardNumber;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal balanceInr = BigDecimal.ZERO;

    private Long activeTapStationId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardStatus status = CardStatus.ACTIVE;

    @Version
    private Long version;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", unique = true)
    private User owner;

    public MetroSmartCard() {
    }

    public MetroSmartCard(String cardNumber, BigDecimal balanceInr, User owner) {
        this.cardNumber = cardNumber;
        this.balanceInr = balanceInr;
        this.owner = owner;
        this.status = CardStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public BigDecimal getBalanceInr() { return balanceInr; }
    public void setBalanceInr(BigDecimal balanceInr) { this.balanceInr = balanceInr; }

    public Long getActiveTapStationId() { return activeTapStationId; }
    public void setActiveTapStationId(Long activeTapStationId) { this.activeTapStationId = activeTapStationId; }

    public CardStatus getStatus() { return status; }
    public void setStatus(CardStatus status) { this.status = status; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}
