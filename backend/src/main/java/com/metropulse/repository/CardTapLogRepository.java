package com.metropulse.repository;

import com.metropulse.model.CardTapLog;
import com.metropulse.model.enums.TapStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CardTapLogRepository extends JpaRepository<CardTapLog, Long> {
    Optional<CardTapLog> findFirstBySmartCardIdAndStatusOrderByTapInTimeDesc(Long smartCardId, TapStatus status);

    @Query("SELECT l FROM CardTapLog l JOIN FETCH l.entryStation LEFT JOIN FETCH l.exitStation WHERE l.smartCard.id = :cardId ORDER BY l.tapInTime DESC")
    List<CardTapLog> findBySmartCardIdWithStations(@Param("cardId") Long cardId);

    @Query("SELECT l FROM CardTapLog l JOIN FETCH l.smartCard c JOIN FETCH c.owner JOIN FETCH l.entryStation WHERE l.status = :status AND l.entryStation.stationCode = :stationCode")
    List<CardTapLog> findActiveByEntryStation(@Param("status") TapStatus status, @Param("stationCode") String stationCode);

    @Query("SELECT COALESCE(SUM(l.fareDeductedInr + l.penaltyInr), 0) FROM CardTapLog l")
    BigDecimal sumTotalSmartCardRevenue();

    @Query("SELECT l.entryStation.stationCode, l.entryStation.stationName, COUNT(l) FROM CardTapLog l GROUP BY l.entryStation.stationCode, l.entryStation.stationName")
    List<Object[]> countTapsByEntryStation();
}
