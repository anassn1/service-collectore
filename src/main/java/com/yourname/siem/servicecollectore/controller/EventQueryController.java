package com.yourname.siem.servicecollectore.controller;


import com.yourname.siem.servicecollectore.entity.EventEntity;
import com.yourname.siem.servicecollectore.repository.EventRepository;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/events")
public class EventQueryController {

    private final EventRepository repo;

    public EventQueryController(EventRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Page<EventEntity> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) String sourceType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("eventTime").descending());
        if (sourceType == null || sourceType.isBlank()) {
            return repo.findByEventTimeBetween(from, to, pageable);
        }
        return repo.findBySourceTypeAndEventTimeBetween(sourceType, from, to, pageable);
    }
}