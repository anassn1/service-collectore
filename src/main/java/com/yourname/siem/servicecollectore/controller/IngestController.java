package com.yourname.siem.servicecollectore.controller;


import com.yourname.siem.servicecollectore.dto.IngestRequest;
import com.yourname.siem.servicecollectore.service.IngestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ingest")
public class IngestController {

    private final IngestService ingestService;

    public IngestController(IngestService ingestService) {
        this.ingestService = ingestService;
    }

    @PostMapping
    public ResponseEntity<Void> ingest(@RequestBody IngestRequest request) {
        ingestService.ingest(request);
        return ResponseEntity.accepted().build();
    }
}