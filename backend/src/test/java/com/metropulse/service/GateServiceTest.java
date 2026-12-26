package com.metropulse.service;

import com.metropulse.dto.FareDtos.FareCalculationResponse;
import com.metropulse.dto.GateDtos.GateDirection;
import com.metropulse.dto.GateDtos.GateScanRequest;
import com.metropulse.dto.GateDtos.GateScanResponse;
import com.metropulse.dto.GateDtos.ScanMode;
import com.metropulse.exception.ConflictException;
import com.metropulse.model.*;
import com.metropulse.model.enums.TicketStatus;
import com.metropulse.model.enums.TicketType;
import com.metropulse.model.enums.TapStatus;
import com.metropulse.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GateServiceTest {

    @Mock
    private JourneyTicketRepository ticketRepository;
    @Mock
    private MetroSmartCardRepository smartCardRepository;
    @Mock
    private MetroStationRepository stationRepository;
    @Mock
    private CardTapLogRepository tapLogRepository;
    @Mock
    private WalletTransactionRepository walletTxRepository;
    @Mock
    private FareService fareService;

    @InjectMocks
    private GateService gateService;

    private MetroStation pcmc;
    private MetroStation swargate;
    private User commuter;

    @BeforeEach
    void setUp() {
        pcmc = new MetroStation("PCMC", "PCMC Bhavan", "Purple", 1, false);
        pcmc.setId(1L);
        swargate = new MetroStation("SWARGATE", "Swargate", "Purple", 8, false);
        swargate.setId(8L);
        commuter = new User("Aarav", "aarav@test.com", "9800000003", "pass", com.metropulse.model.enums.Role.COMMUTER);
    }

    @Test
    void qrEntry_duplicateEntry_throwsConflict() {
        JourneyTicket ticket = new JourneyTicket();
        ticket.setQrToken("MP-QR-TEST1");
        ticket.setStatus(TicketStatus.ENTERED);
        ticket.setValidUntil(LocalDateTime.now().plusHours(6));
        ticket.setOriginStation(pcmc);
        ticket.setDestinationStation(swargate);
        ticket.setCommuter(commuter);

        when(stationRepository.findByStationCode("PCMC")).thenReturn(Optional.of(pcmc));
        when(ticketRepository.findByQrToken("MP-QR-TEST1")).thenReturn(Optional.of(ticket));

        GateScanRequest req = new GateScanRequest(ScanMode.QR_TICKET, "MP-QR-TEST1", "PCMC", GateDirection.ENTRY);
        assertThrows(ConflictException.class, () -> gateService.processGateScan(req));
    }

    @Test
    void qrEntry_alreadyExited_throwsConflict() {
        JourneyTicket ticket = new JourneyTicket();
        ticket.setQrToken("MP-QR-EXITED");
        ticket.setStatus(TicketStatus.EXITED);
        ticket.setValidUntil(LocalDateTime.now().plusHours(6));
        ticket.setOriginStation(pcmc);
        ticket.setDestinationStation(swargate);
        ticket.setCommuter(commuter);

        when(stationRepository.findByStationCode("PCMC")).thenReturn(Optional.of(pcmc));
        when(ticketRepository.findByQrToken("MP-QR-EXITED")).thenReturn(Optional.of(ticket));

        GateScanRequest req = new GateScanRequest(ScanMode.QR_TICKET, "MP-QR-EXITED", "PCMC", GateDirection.ENTRY);
        assertThrows(ConflictException.class, () -> gateService.processGateScan(req));
    }

    @Test
    void qrEntry_expiredTicket_throwsConflict() {
        JourneyTicket ticket = new JourneyTicket();
        ticket.setQrToken("MP-QR-EXP");
        ticket.setStatus(TicketStatus.ISSUED);
        ticket.setValidUntil(LocalDateTime.now().minusMinutes(5));
        ticket.setOriginStation(pcmc);
        ticket.setDestinationStation(swargate);
        ticket.setCommuter(commuter);

        when(stationRepository.findByStationCode("PCMC")).thenReturn(Optional.of(pcmc));
        when(ticketRepository.findByQrToken("MP-QR-EXP")).thenReturn(Optional.of(ticket));

        GateScanRequest req = new GateScanRequest(ScanMode.QR_TICKET, "MP-QR-EXP", "PCMC", GateDirection.ENTRY);
        assertThrows(ConflictException.class, () -> gateService.processGateScan(req));
    }

    @Test
    void smartCardExit_deductsLoyaltyFareAtomically() {
        MetroSmartCard card = new MetroSmartCard("MP-CARD-1001", BigDecimal.valueOf(100.00), commuter);
        card.setId(10L);
        card.setActiveTapStationId(1L);

        CardTapLog tapLog = new CardTapLog();
        tapLog.setSmartCard(card);
        tapLog.setEntryStation(pcmc);
        tapLog.setTapInTime(LocalDateTime.now().minusMinutes(20));
        tapLog.setStatus(TapStatus.IN_TRANSIT);

        when(stationRepository.findByStationCode("SWARGATE")).thenReturn(Optional.of(swargate));
        when(smartCardRepository.findByCardNumber("MP-CARD-1001")).thenReturn(Optional.of(card));
        when(stationRepository.findById(1L)).thenReturn(Optional.of(pcmc));
        when(fareService.calculateFare("PCMC", "SWARGATE")).thenReturn(
                new FareCalculationResponse("PCMC", "PCMC Bhavan", "Purple", "SWARGATE", "Swargate", "Purple",
                        7, false, null, BigDecimal.valueOf(30.00), BigDecimal.valueOf(54.00), BigDecimal.valueOf(27.00), BigDecimal.ZERO)
        );
        when(tapLogRepository.findFirstBySmartCardIdAndStatusOrderByTapInTimeDesc(10L, TapStatus.IN_TRANSIT))
                .thenReturn(Optional.of(tapLog));

        GateScanRequest req = new GateScanRequest(ScanMode.SMART_CARD, "MP-CARD-1001", "SWARGATE", GateDirection.EXIT);
        GateScanResponse res = gateService.processGateScan(req);

        assertTrue(res.cleared());
        assertEquals(0, BigDecimal.valueOf(27.00).compareTo(res.fareDeductedInr()));
        assertEquals(0, BigDecimal.valueOf(73.00).compareTo(res.remainingBalanceInr()));
        assertNull(card.getActiveTapStationId());
        verify(smartCardRepository).save(card);
        verify(walletTxRepository).save(any(WalletTransaction.class));
    }

    @Test
    void smartCardExit_insufficientBalance_throwsConflict() {
        MetroSmartCard card = new MetroSmartCard("MP-CARD-LOW", BigDecimal.valueOf(15.00), commuter);
        card.setId(11L);
        card.setActiveTapStationId(1L);

        when(stationRepository.findByStationCode("SWARGATE")).thenReturn(Optional.of(swargate));
        when(smartCardRepository.findByCardNumber("MP-CARD-LOW")).thenReturn(Optional.of(card));
        when(stationRepository.findById(1L)).thenReturn(Optional.of(pcmc));
        when(fareService.calculateFare("PCMC", "SWARGATE")).thenReturn(
                new FareCalculationResponse("PCMC", "PCMC Bhavan", "Purple", "SWARGATE", "Swargate", "Purple",
                        7, false, null, BigDecimal.valueOf(30.00), BigDecimal.valueOf(54.00), BigDecimal.valueOf(27.00), BigDecimal.ZERO)
        );

        GateScanRequest req = new GateScanRequest(ScanMode.SMART_CARD, "MP-CARD-LOW", "SWARGATE", GateDirection.EXIT);
        assertThrows(ConflictException.class, () -> gateService.processGateScan(req));
    }
}
