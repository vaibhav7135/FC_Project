package com.metropulse.repository;

import com.metropulse.model.ServiceAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ServiceAlertRepository extends JpaRepository<ServiceAlert, Long> {
    @Query("SELECT a FROM ServiceAlert a JOIN FETCH a.publishedBy WHERE a.active = true ORDER BY a.publishedAt DESC")
    List<ServiceAlert> findAllActiveOrderByPublishedAtDesc();

    @Query("SELECT a FROM ServiceAlert a JOIN FETCH a.publishedBy ORDER BY a.publishedAt DESC")
    List<ServiceAlert> findAllWithPublisherOrderByPublishedAtDesc();
}
