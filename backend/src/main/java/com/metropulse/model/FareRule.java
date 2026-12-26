package com.metropulse.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "fare_rules")
public class FareRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer minStations;

    @Column(nullable = false)
    private Integer maxStations;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseFareInr;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal peakSurchargeInr = BigDecimal.ZERO;

    public FareRule() {
    }

    public FareRule(Integer minStations, Integer maxStations, BigDecimal baseFareInr, BigDecimal peakSurchargeInr) {
        this.minStations = minStations;
        this.maxStations = maxStations;
        this.baseFareInr = baseFareInr;
        this.peakSurchargeInr = peakSurchargeInr;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getMinStations() { return minStations; }
    public void setMinStations(Integer minStations) { this.minStations = minStations; }

    public Integer getMaxStations() { return maxStations; }
    public void setMaxStations(Integer maxStations) { this.maxStations = maxStations; }

    public BigDecimal getBaseFareInr() { return baseFareInr; }
    public void setBaseFareInr(BigDecimal baseFareInr) { this.baseFareInr = baseFareInr; }

    public BigDecimal getPeakSurchargeInr() { return peakSurchargeInr; }
    public void setPeakSurchargeInr(BigDecimal peakSurchargeInr) { this.peakSurchargeInr = peakSurchargeInr; }
}
