package com.metropulse.model;

import com.metropulse.model.enums.TapStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "card_tap_logs")
public class CardTapLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "smart_card_id", nullable = false)
    private MetroSmartCard smartCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entry_station_id", nullable = false)
    private MetroStation entryStation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exit_station_id")
    private MetroStation exitStation;

    @Column(precision = 10, scale = 2)
    private BigDecimal fareDeductedInr = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal penaltyInr = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime tapInTime = LocalDateTime.now();

    private LocalDateTime tapOutTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TapStatus status = TapStatus.IN_TRANSIT;

    public CardTapLog() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MetroSmartCard getSmartCard() { return smartCard; }
    public void setSmartCard(MetroSmartCard smartCard) { this.smartCard = smartCard; }

    public MetroStation getEntryStation() { return entryStation; }
    public void setEntryStation(MetroStation entryStation) { this.entryStation = entryStation; }

    public MetroStation getExitStation() { return exitStation; }
    public void setExitStation(MetroStation exitStation) { this.exitStation = exitStation; }

    public BigDecimal getFareDeductedInr() { return fareDeductedInr; }
    public void setFareDeductedInr(BigDecimal fareDeductedInr) { this.fareDeductedInr = fareDeductedInr; }

    public BigDecimal getPenaltyInr() { return penaltyInr; }
    public void setPenaltyInr(BigDecimal penaltyInr) { this.penaltyInr = penaltyInr; }

    public LocalDateTime getTapInTime() { return tapInTime; }
    public void setTapInTime(LocalDateTime tapInTime) { this.tapInTime = tapInTime; }

    public LocalDateTime getTapOutTime() { return tapOutTime; }
    public void setTapOutTime(LocalDateTime tapOutTime) { this.tapOutTime = tapOutTime; }

    public TapStatus getStatus() { return status; }
    public void setStatus(TapStatus status) { this.status = status; }
}
