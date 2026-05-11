package com.yourname.siem.servicecollectore.dto;


import java.time.Instant;

public record IngestRequest(
        String sourceIp,
        String sourceType,
        String vendor,
        String product,
        String raw,
        Instant eventTime
) {}