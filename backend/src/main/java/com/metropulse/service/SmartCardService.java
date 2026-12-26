package com.metropulse.service;

import com.metropulse.dto.SmartCardDtos.*;
import com.metropulse.exception.ConflictException;
import com.metropulse.exception.ResourceNotFoundException;
import com.metropulse.model.CardTapLog;
import com.metropulse.model.MetroSmartCard;
import com.metropulse.model.User;
import com.metropulse.model.WalletTransaction;
import com.metropulse.model.enums.CardStatus;
import com.metropulse.model.enums.WalletTxType;
import com.metropulse.repository.CardTapLogRepository;
import com.metropulse.repository.MetroSmartCardRepository;
import com.metropulse.repository.UserRepository;
import com.metropulse.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SmartCardService {

    private final MetroSmartCardRepository smartCardRepository;
    private final UserRepository userRepository;
    private final WalletTransactionRepository walletTxRepository;
    private final CardTapLogRepository tapLogRepository;

    public SmartCardService(MetroSmartCardRepository smartCardRepository,
                            UserRepository userRepository,
                            WalletTransactionRepository walletTxRepository,
                            CardTapLogRepository tapLogRepository) {
        this.smartCardRepository = smartCardRepository;
        this.userRepository = userRepository;
        this.walletTxRepository = walletTxRepository;
        this.tapLogRepository = tapLogRepository;
    }

    @Transactional
    public SmartCardResponse linkCard(String userEmail, LinkCardRequest request) {
        User commuter = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (smartCardRepository.findByOwnerId(commuter.getId()).isPresent()) {
            throw new ConflictException("Commuter already has a linked Metro Smart Card");
        }

        String normalizedCard = request.cardNumber().trim().toUpperCase();
        if (smartCardRepository.existsByCardNumber(normalizedCard)) {
            throw new ConflictException("Smart Card number already registered: " + normalizedCard);
        }

        MetroSmartCard card = new MetroSmartCard(normalizedCard, BigDecimal.ZERO, commuter);
        MetroSmartCard saved = smartCardRepository.save(card);
        return buildCardResponse(saved);
    }

    @Transactional
    public SmartCardResponse recharge(String userEmail, RechargeRequest request) {
        User commuter = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        MetroSmartCard card = smartCardRepository.findByOwnerId(commuter.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No Smart Card linked to this account. Please link a card first."));

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new ConflictException("Smart Card is blocked and cannot be recharged");
        }

        BigDecimal newBalance = card.getBalanceInr().add(request.amountInr());
        card.setBalanceInr(newBalance);
        MetroSmartCard saved = smartCardRepository.save(card);

        WalletTransaction tx = new WalletTransaction();
        tx.setSmartCard(saved);
        tx.setTxType(WalletTxType.RECHARGE);
        tx.setAmountInr(request.amountInr());
        tx.setBalanceAfterInr(newBalance);
        tx.setDescription("Online Smart Card Top-up");
        walletTxRepository.save(tx);

        return buildCardResponse(saved);
    }

    public SmartCardResponse getMySmartCard(String userEmail) {
        User commuter = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        MetroSmartCard card = smartCardRepository.findByOwnerId(commuter.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No Smart Card linked to your account"));

        return buildCardResponse(card);
    }

    private SmartCardResponse buildCardResponse(MetroSmartCard card) {
        List<WalletTransactionResponse> txs = walletTxRepository.findBySmartCardIdOrderByCreatedAtDesc(card.getId())
                .stream()
                .map(t -> new WalletTransactionResponse(
                        t.getId(), t.getTxType(), t.getAmountInr(), t.getBalanceAfterInr(), t.getDescription(), t.getCreatedAt()
                ))
                .toList();

        List<CardTapLogResponse> taps = tapLogRepository.findBySmartCardIdWithStations(card.getId())
                .stream()
                .map(l -> new CardTapLogResponse(
                        l.getId(),
                        l.getEntryStation().getStationCode(),
                        l.getEntryStation().getStationName(),
                        l.getExitStation() != null ? l.getExitStation().getStationCode() : null,
                        l.getExitStation() != null ? l.getExitStation().getStationName() : null,
                        l.getFareDeductedInr(),
                        l.getPenaltyInr(),
                        l.getTapInTime(),
                        l.getTapOutTime(),
                        l.getStatus()
                ))
                .toList();

        return new SmartCardResponse(
                card.getId(),
                card.getCardNumber(),
                card.getBalanceInr(),
                card.getActiveTapStationId(),
                card.getStatus(),
                txs,
                taps
        );
    }
}
