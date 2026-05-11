package com.yourname.siem.servicecollectore.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourname.siem.servicecollectore.dto.IngestRequest;
import com.yourname.siem.servicecollectore.dto.NormalizedEvent;
import com.yourname.siem.servicecollectore.entity.EventEntity;
import com.yourname.siem.servicecollectore.parser.LogParser;
import com.yourname.siem.servicecollectore.parser.LogParsingException;
import com.yourname.siem.servicecollectore.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;

@Service
public class IngestService {

    private final List<LogParser> parsers;
    private final EventRepository eventRepository;
    private final ObjectMapper objectMapper;

    public IngestService(List<LogParser> parsers, EventRepository eventRepository, ObjectMapper objectMapper) {
        this.parsers = parsers;
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
    }

    public void ingest(IngestRequest request) {
        NormalizedEvent normalized = parse(request);
        EventEntity entity = mapToEntity(normalized);
        eventRepository.save(entity);
    }

    private NormalizedEvent parse(IngestRequest request) {
        LogParser parser = parsers.stream()
                .filter(p -> p.supports(request.sourceType(), request.vendor(), request.product()))
                .findFirst()
                .orElseGet(this::defaultParser);

        try {
            return parser.parse(request);
        } catch (LogParsingException ex) {
            NormalizedEvent ev = new NormalizedEvent();
            ev.setSourceIp(request.sourceIp());
            ev.setSourceType(request.sourceType());
            ev.setVendor(request.vendor());
            ev.setProduct(request.product());
            ev.setRaw(request.raw());
            ev.setEventTime(request.eventTime() != null ? request.eventTime() : Instant.now());
            ev.setReceivedAt(Instant.now());
            ev.setFacility("unknown");
            ev.setSeverity("ERROR");
            ev.setNormalizedSeverity("HIGH");
            ev.setEventType("parse_error");
            ev.setFields(new HashMap<>());
            ev.getFields().put("error", ex.getMessage());
            return ev;
        }
    }

    private LogParser defaultParser() {
        return new LogParser() {
            @Override
            public boolean supports(String s, String v, String p) {
                return true;
            }

            @Override
            public NormalizedEvent parse(IngestRequest request) {
                NormalizedEvent ev = new NormalizedEvent();
                ev.setSourceIp(request.sourceIp());
                ev.setSourceType(request.sourceType());
                ev.setVendor(request.vendor());
                ev.setProduct(request.product());
                ev.setRaw(request.raw());
                ev.setEventTime(request.eventTime() != null ? request.eventTime() : Instant.now());
                ev.setReceivedAt(Instant.now());
                ev.setFacility("unknown");
                ev.setSeverity("INFO");
                ev.setNormalizedSeverity("LOW");
                ev.setEventType("raw_log");
                ev.setFields(new HashMap<>());
                return ev;
            }
        };
    }

    private EventEntity mapToEntity(NormalizedEvent ev) {
        EventEntity e = new EventEntity();
        e.setReceivedAt(ev.getReceivedAt() != null ? ev.getReceivedAt() : Instant.now());
        e.setEventTime(ev.getEventTime() != null ? ev.getEventTime() : Instant.now());
        e.setSourceIp(ev.getSourceIp());
        e.setSourceType(ev.getSourceType());
        e.setVendor(ev.getVendor());
        e.setProduct(ev.getProduct());
        e.setFacility(ev.getFacility());
        e.setSeverity(ev.getSeverity());
        e.setNormalizedSeverity(ev.getNormalizedSeverity());
        e.setEventType(ev.getEventType());
        e.setRaw(ev.getRaw());

        try {
            e.setFieldsJson(objectMapper.writeValueAsString(ev.getFields()));
        } catch (JsonProcessingException ex) {
            e.setFieldsJson("{}");
        }

        return e;
    }
}