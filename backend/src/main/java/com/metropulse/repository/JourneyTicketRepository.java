package com.metropulse.repository;

import com.metropulse.model.JourneyTicket;
import com.metropulse.model.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface JourneyTicketRepository extends JpaRepository<JourneyTicket, Long> {
    Optional<JourneyTicket> findByQrToken(String qrToken);

    @Query("SELECT t FROM JourneyTicket t JOIN FETCH t.originStation JOIN FETCH t.destinationStation WHERE t.commuter.id = :commuterId ORDER BY t.issuedAt DESC")
    List<JourneyTicket> findByCommuterIdWithStations(@Param("commuterId") Long commuterId);

    @Query("SELECT t FROM JourneyTicket t JOIN FETCH t.commuter JOIN FETCH t.originStation WHERE t.status = :status AND t.originStation.stationCode = :stationCode")
    List<JourneyTicket> findActiveByOriginStation(@Param("status") TicketStatus status, @Param("stationCode") String stationCode);

    @Query("SELECT COALESCE(SUM(t.farePaidInr), 0) FROM JourneyTicket t")
    BigDecimal sumTotalTicketRevenue();

    @Query("SELECT t.originStation.stationCode, t.originStation.stationName, COUNT(t) FROM JourneyTicket t GROUP BY t.originStation.stationCode, t.originStation.stationName")
    List<Object[]> countTripsByOriginStation();
}
