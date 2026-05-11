package com.yourname.siem.servicecollectore.parser;

import com.yourname.siem.servicecollectore.dto.IngestRequest;
import com.yourname.siem.servicecollectore.dto.NormalizedEvent;

public interface LogParser {

    boolean supports(String sourceType, String vendor, String product);

    NormalizedEvent parse(IngestRequest request); // pas de throws Exception
}