package com.yourname.siem.servicecollectore.parser;

import com.yourname.siem.servicecollectore.dto.IngestRequest;
import com.yourname.siem.servicecollectore.dto.NormalizedEvent;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class CiscoAsaLikeParser implements LogParser {

    private static final Pattern CONN_PATTERN =
            Pattern.compile("src=(\\S+) dst=(\\S+) sport=(\\d+) dport=(\\d+)");

    @Override
    public boolean supports(String sourceType, String vendor, String product) {
        return "firewall".equalsIgnoreCase(sourceType)
                && "cisco".equalsIgnoreCase(vendor);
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
        ev.setFacility("security");
        ev.setSeverity("INFO");
        ev.setEventType("generic_log");
        ev.setFields(new HashMap<>());

        if (request.raw() != null) {
            Matcher m = CONN_PATTERN.matcher(request.raw());
            if (m.find()) {
                ev.getFields().put("src_ip", m.group(1));
                ev.getFields().put("dst_ip", m.group(2));
                ev.getFields().put("src_port", Integer.parseInt(m.group(3)));
                ev.getFields().put("dst_port", Integer.parseInt(m.group(4)));
                ev.setEventType("connection_allowed");
            }
        }

        return ev;
    }
}