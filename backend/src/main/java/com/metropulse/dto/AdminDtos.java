package com.metropulse.dto;

import com.metropulse.model.enums.AlertSeverity;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AdminDtos {

    public record CreateAlertRequest(
            @NotBlank(message = "Line name is required") String lineName,
            @NotNull(message = "Severity is required") AlertSeverity severity,
            @NotBlank(message = "Message is required") String message
    ) {}

    public record AlertResponse(
            Long id,
            String lineName,
            AlertSeverity severity,
            String message,
            LocalDateTime publishedAt,
            boolean active,
            String publishedBy
    ) {}

    public record StationRequest(
            @NotBlank(message = "Station code is required") String stationCode,
            @NotBlank(message = "Station name is required") String stationName,
            @NotBlank(message = "Line name is required") String lineName,
            @NotNull(message = "Sequence order is required") @Min(1) Integer sequenceOrder,
            boolean interchange
    ) {}

    public record FareRuleRequest(
            @NotNull @Min(0) Integer minStations,
            @NotNull @Min(1) Integer maxStations,
            @NotNull BigDecimal baseFareInr,
            @NotNull BigDecimal peakSurchargeInr
    ) {}

    public record StationRidershipItem(
            String stationCode,
            String stationName,
            long qrTrips,
            long smartCardTrips,
            long totalTrips
    ) {}

    public record RidershipDashboardResponse(
            long totalQrTickets,
            long totalSmartCardTrips,
            long totalTrips,
            BigDecimal totalQrRevenueInr,
            BigDecimal totalSmartCardRevenueInr,
            BigDecimal totalRevenueInr,
            List<StationRidershipItem> stationBreakdown
    ) {}
}
