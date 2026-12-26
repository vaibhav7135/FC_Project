package com.metropulse.model;

import jakarta.persistence.*;

@Entity
@Table(name = "metro_stations")
public class MetroStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String stationCode;

    @Column(nullable = false, length = 100)
    private String stationName;

    @Column(nullable = false, length = 30)
    private String lineName;

    @Column(nullable = false)
    private Integer sequenceOrder;

    @Column(nullable = false)
    private boolean interchange = false;

    public MetroStation() {
    }

    public MetroStation(String stationCode, String stationName, String lineName, Integer sequenceOrder, boolean interchange) {
        this.stationCode = stationCode;
        this.stationName = stationName;
        this.lineName = lineName;
        this.sequenceOrder = sequenceOrder;
        this.interchange = interchange;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStationCode() { return stationCode; }
    public void setStationCode(String stationCode) { this.stationCode = stationCode; }

    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public String getLineName() { return lineName; }
    public void setLineName(String lineName) { this.lineName = lineName; }

    public Integer getSequenceOrder() { return sequenceOrder; }
    public void setSequenceOrder(Integer sequenceOrder) { this.sequenceOrder = sequenceOrder; }

    public boolean isInterchange() { return interchange; }
    public void setInterchange(boolean interchange) { this.interchange = interchange; }
}
