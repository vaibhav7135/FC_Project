package com.metropulse.dto;

import java.math.BigDecimal;

public class FareDtos {

    public record FareCalculationResponse(
            String fromStationCode,
            String fromStationName,
            String fromLine,
            String toStationCode,
            String toStationName,
            String toLine,
            int stationHops,
            boolean interchangeRequired,
            String interchangeStation,
            BigDecimal singleTicketFareInr,
            BigDecimal returnTicketFareInr,
            BigDecimal smartCardFareInr,
            BigDecimal peakSurchargeInr
    ) {}
}
