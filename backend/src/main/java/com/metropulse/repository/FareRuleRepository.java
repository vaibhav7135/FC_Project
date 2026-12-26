package com.metropulse.repository;

import com.metropulse.model.FareRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FareRuleRepository extends JpaRepository<FareRule, Long> {
    List<FareRule> findAllByOrderByMinStationsAsc();

    @Query("SELECT f FROM FareRule f WHERE :hops BETWEEN f.minStations AND f.maxStations")
    Optional<FareRule> findRuleForHops(@Param("hops") int hops);
}
