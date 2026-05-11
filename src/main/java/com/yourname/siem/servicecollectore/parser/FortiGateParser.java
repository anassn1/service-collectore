package com.yourname.siem.servicecollectore.parser;

import com.yourname.siem.servicecollectore.dto.IngestRequest;
import com.yourname.siem.servicecollectore.dto.NormalizedEvent;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class FortiGateParser implements LogParser {

    private static final Pattern KV_PATTERN = Pattern.compile("(\\w+)=([^\\s]+)");

    @Override
    public boolean supports(String sourceType, String vendor, String product) {
        return "syslog".equalsIgnoreCase(sourceType)
                && "fortinet".equalsIgnoreCase(vendor)
                && "fortigate".equalsIgnoreCase(product);
    }

    @Override
    public NormalizedEvent parse(IngestRequest request) {
        String rawMessage = request.raw();
        String sourceIp = request.sourceIp();

        Map<String, Object> kv = new HashMap<>();
        Matcher matcher = KV_PATTERN.matcher(rawMessage);

        while (matcher.find()) {
            kv.put(matcher.group(1).toLowerCase(), matcher.group(2));
        }

        NormalizedEvent event = new NormalizedEvent();
        event.setRaw(rawMessage);
        event.setFields(kv);
        event.setVendor("Fortinet");
        event.setProduct("FortiGate");
        event.setEventType((String) kv.getOrDefault("type", "unknown"));

        String severity = (String) kv.get("severity");
        if (severity == null) {
            severity = (String) kv.get("level");
        }
        if (severity == null || severity.isBlank()) {
            severity = "unknown";
        }

        event.setSeverity(severity);
        event.setNormalizedSeverity(mapSeverityToNormalized(severity));

        event.setSourceIp((String) kv.getOrDefault("srcip", sourceIp));
        event.setSourceType(request.sourceType());
        event.setFacility("syslog");
        event.setEventTime(request.eventTime() != null ? request.eventTime() : Instant.now());
        event.setReceivedAt(Instant.now());

        return event;
    }

    private String mapSeverityToNormalized(String rawSeverity) {
        if (rawSeverity == null) {
            return "LOW";
        }

        String s = rawSeverity.trim().toLowerCase();

        if (s.contains("emerg") || s.contains("panic") || s.contains("alert") || s.contains("crit")) {
            return "CRITICAL";
        }

        if (s.contains("err") || s.contains("error") || s.contains("fail")) {
            return "HIGH";
        }

        if (s.contains("warn")) {
            return "MEDIUM";
        }

        if (s.contains("notice")) {
            return "MEDIUM";
        }

        return "LOW";
    }
}