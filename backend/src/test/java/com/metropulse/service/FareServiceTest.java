package com.metropulse.service;

import com.metropulse.dto.FareDtos.FareCalculationResponse;
import com.metropulse.exception.BadRequestException;
import com.metropulse.model.FareRule;
import com.metropulse.model.MetroStation;
import com.metropulse.repository.FareRuleRepository;
import com.metropulse.repository.MetroStationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FareServiceTest {

    @Mock
    private MetroStationRepository stationRepository;

    @Mock
    private FareRuleRepository fareRuleRepository;

    @InjectMocks
    private FareService fareService;

    private MetroStation pcmc;
    private MetroStation swargate;
    private MetroStation civilCourtPurple;
    private MetroStation civilCourtAqua;
    private MetroStation vanaz;

    @BeforeEach
    void setUp() {
        pcmc = new MetroStation("PCMC", "PCMC Bhavan", "Purple", 1, false);
        civilCourtPurple = new MetroStation("CIVIL_COURT", "Civil Court", "Purple", 6, true);
        swargate = new MetroStation("SWARGATE", "Swargate", "Purple", 8, false);
        vanaz = new MetroStation("VANAZ", "Vanaz", "Aqua", 1, false);
        civilCourtAqua = new MetroStation("CIVIL_COURT_AQ", "Civil Court Aqua", "Aqua", 5, true);
    }

    @Test
    void calculateFare_sameLine_appliesSlabAndSmartCardDiscount() {
        when(stationRepository.findByStationCode("PCMC")).thenReturn(Optional.of(pcmc));
        when(stationRepository.findByStationCode("SWARGATE")).thenReturn(Optional.of(swargate));
        when(fareRuleRepository.findRuleForHops(7))
                .thenReturn(Optional.of(new FareRule(6, 9, BigDecimal.valueOf(30.00), BigDecimal.ZERO)));

        FareCalculationResponse response = fareService.calculateFare("PCMC", "SWARGATE");

        assertEquals(7, response.stationHops());
        assertFalse(response.interchangeRequired());
        assertEquals(0, BigDecimal.valueOf(30.00).compareTo(response.singleTicketFareInr()));
        assertEquals(0, BigDecimal.valueOf(27.00).compareTo(response.smartCardFareInr()));
        assertEquals(0, BigDecimal.valueOf(54.00).compareTo(response.returnTicketFareInr()));
    }

    @Test
    void calculateFare_crossLine_setsInterchangeFlagAndComputesHops() {
        when(stationRepository.findByStationCode("PCMC")).thenReturn(Optional.of(pcmc));
        when(stationRepository.findByStationCode("VANAZ")).thenReturn(Optional.of(vanaz));
        when(stationRepository.findByLineNameOrderBySequenceOrderAsc("Purple")).thenReturn(List.of(pcmc, civilCourtPurple, swargate));
        when(stationRepository.findByLineNameOrderBySequenceOrderAsc("Aqua")).thenReturn(List.of(vanaz, civilCourtAqua));
        // PCMC(1)->CivilCourt(6) = 5 + Vanaz(1)->CivilCourtAqua(5) = 4 + 1 transfer = 10 hops
        when(fareRuleRepository.findRuleForHops(10))
                .thenReturn(Optional.of(new FareRule(10, 20, BigDecimal.valueOf(40.00), BigDecimal.ZERO)));

        FareCalculationResponse response = fareService.calculateFare("PCMC", "VANAZ");

        assertTrue(response.interchangeRequired());
        assertEquals(10, response.stationHops());
        assertEquals("Civil Court", response.interchangeStation());
        assertEquals(0, BigDecimal.valueOf(40.00).compareTo(response.singleTicketFareInr()));
        assertEquals(0, BigDecimal.valueOf(36.00).compareTo(response.smartCardFareInr()));
    }

    @Test
    void calculateFare_sameStation_throwsBadRequest() {
        when(stationRepository.findByStationCode("PCMC")).thenReturn(Optional.of(pcmc));

        assertThrows(BadRequestException.class, () -> fareService.calculateFare("PCMC", "PCMC"));
    }
}
