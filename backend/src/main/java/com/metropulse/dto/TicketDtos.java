package com.metropulse.dto;

import com.metropulse.model.enums.TicketStatus;
import com.metropulse.model.enums.TicketType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TicketDtos {

    public enum PaymentMethod {
        SMART_CARD,
        UPI
    }

    public record BookTicketRequest(
            @NotBlank(message = "Origin station code is required") String fromStationCode,
            @NotBlank(message = "Destination station code is required") String toStationCode,
            @NotNull(message = "Ticket type is required") TicketType ticketType,
            PaymentMethod paymentMethod
    ) {}

    public record TicketResponse(
            Long id,
            String qrToken,
            TicketType ticketType,
            BigDecimal farePaidInr,
            TicketStatus status,
            String fromStationCode,
            String fromStationName,
            String toStationCode,
            String toStationName,
            LocalDateTime issuedAt,
            LocalDateTime validUntil,
            LocalDateTime enteredAt,
            LocalDateTime exitedAt
    ) {}
}
