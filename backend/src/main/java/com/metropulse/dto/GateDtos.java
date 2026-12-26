package com.metropulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class GateDtos {

    public enum ScanMode {
        QR_TICKET,
        SMART_CARD
    }

    public enum GateDirection {
        ENTRY,
        EXIT
    }

    public record GateScanRequest(
            @NotNull(message = "Scan mode is required") ScanMode scanMode,
            @NotBlank(message = "Token or Card Number is required") String tokenOrCardNumber,
            @NotBlank(message = "Station code is required") String stationCode,
            @NotNull(message = "Gate direction is required") GateDirection direction
    ) {}

    public record GateScanResponse(
            boolean cleared,
            String message,
            ScanMode scanMode,
            GateDirection direction,
            String stationCode,
            String commuterName,
            BigDecimal fareDeductedInr,
            BigDecimal penaltyInr,
            BigDecimal remainingBalanceInr,
            String ticketStatus,
            LocalDateTime timestamp
    ) {}

    public record ActiveCommuterResponse(
            String type,
            String identifier,
            String commuterName,
            String entryStationCode,
            String entryStationName,
            LocalDateTime enteredAt
    ) {}
}
