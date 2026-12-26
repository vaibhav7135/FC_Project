package com.metropulse.model;

import com.metropulse.model.enums.TicketStatus;
import com.metropulse.model.enums.TicketType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "journey_tickets")
public class JourneyTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String qrToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketType ticketType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal farePaidInr;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status = TicketStatus.ISSUED;

    @Column(nullable = false)
    private LocalDateTime validUntil;

    private LocalDateTime issuedAt = LocalDateTime.now();

    private LocalDateTime enteredAt;

    private LocalDateTime exitedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commuter_id", nullable = false)
    private User commuter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_station_id", nullable = false)
    private MetroStation originStation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_station_id", nullable = false)
    private MetroStation destinationStation;

    public JourneyTicket() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }

    public TicketType getTicketType() { return ticketType; }
    public void setTicketType(TicketType ticketType) { this.ticketType = ticketType; }

    public BigDecimal getFarePaidInr() { return farePaidInr; }
    public void setFarePaidInr(BigDecimal farePaidInr) { this.farePaidInr = farePaidInr; }

    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }

    public LocalDateTime getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }

    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }

    public LocalDateTime getEnteredAt() { return enteredAt; }
    public void setEnteredAt(LocalDateTime enteredAt) { this.enteredAt = enteredAt; }

    public LocalDateTime getExitedAt() { return exitedAt; }
    public void setExitedAt(LocalDateTime exitedAt) { this.exitedAt = exitedAt; }

    public User getCommuter() { return commuter; }
    public void setCommuter(User commuter) { this.commuter = commuter; }

    public MetroStation getOriginStation() { return originStation; }
    public void setOriginStation(MetroStation originStation) { this.originStation = originStation; }

    public MetroStation getDestinationStation() { return destinationStation; }
    public void setDestinationStation(MetroStation destinationStation) { this.destinationStation = destinationStation; }
}
