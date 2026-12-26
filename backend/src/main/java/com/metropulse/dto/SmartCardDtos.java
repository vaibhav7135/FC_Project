package com.metropulse.dto;

import com.metropulse.model.enums.CardStatus;
import com.metropulse.model.enums.TapStatus;
import com.metropulse.model.enums.WalletTxType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class SmartCardDtos {

    public record LinkCardRequest(
            @NotBlank(message = "Card number is required") String cardNumber
    ) {}

    public record RechargeRequest(
            @NotNull(message = "Recharge amount is required")
            @DecimalMin(value = "50.00", message = "Minimum recharge amount is INR 50")
            BigDecimal amountInr
    ) {}

    public record WalletTransactionResponse(
            Long id,
            WalletTxType txType,
            BigDecimal amountInr,
            BigDecimal balanceAfterInr,
            String description,
            LocalDateTime createdAt
    ) {}

    public record CardTapLogResponse(
            Long id,
            String entryStationCode,
            String entryStationName,
            String exitStationCode,
            String exitStationName,
            BigDecimal fareDeductedInr,
            BigDecimal penaltyInr,
            LocalDateTime tapInTime,
            LocalDateTime tapOutTime,
            TapStatus status
    ) {}

    public record SmartCardResponse(
            Long id,
            String cardNumber,
            BigDecimal balanceInr,
            Long activeTapStationId,
            CardStatus status,
            List<WalletTransactionResponse> transactions,
            List<CardTapLogResponse> tapLogs
    ) {}
}
