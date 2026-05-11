package com.yourname.siem.servicecollectore.controller;

import com.yourname.siem.servicecollectore.entity.EventEntity;
import com.yourname.siem.servicecollectore.repository.EventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping
    public List<EventEntity> getEvents(
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String service
    ) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "eventTime"));

        if (type != null && service != null) {
            return eventRepository
                    .findByEventTypeIgnoreCaseAndRawContainingIgnoreCase(type, service, pageable)
                    .getContent();
        }

        if (type != null) {
            return eventRepository
                    .findByEventTypeIgnoreCase(type, pageable)
                    .getContent();
        }

        return eventRepository.findAll(pageable).getContent();
    }
}