package com.yourname.siem.servicecollectore.repository;

import com.yourname.siem.servicecollectore.entity.EventEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface EventRepository extends JpaRepository<EventEntity, String> {

    Page<EventEntity> findByEventTimeBetween(Instant from, Instant to, Pageable pageable);

    Page<EventEntity> findBySourceTypeAndEventTimeBetween(
            String sourceType, Instant from, Instant to, Pageable pageable);

    Page<EventEntity> findByEventTypeIgnoreCase(String eventType, Pageable pageable);

    Page<EventEntity> findByEventTypeIgnoreCaseAndRawContainingIgnoreCase(
            String eventType, String service, Pageable pageable);
}