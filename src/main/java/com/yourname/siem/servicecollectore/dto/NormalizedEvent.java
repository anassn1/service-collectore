package com.yourname.siem.servicecollectore.dto;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class NormalizedEvent {

    private String sourceIp;
    private String sourceType;
    private String vendor;
    private String product;
    private String facility;

    // Sévérité telle que fournie par la source (FortiGate, Palo Alto, etc.)
    private String severity;

    // Sévérité normalisée par ton SIEM (LOW / MEDIUM / HIGH / CRITICAL, par ex.)
    private String normalizedSeverity;

    private String eventType;
    private Instant eventTime;
    private Instant receivedAt;
    private String raw;

    // Verdict du module ML : NORMAL / ANOMALY / ATTACK
    private String mlVerdict;

    // Score numérique du modèle (selon ton algo)
    private Double mlScore;

    private Map<String, Object> fields = new HashMap<>();

    public String getSourceIp() {
        return sourceIp;
    }

    public void setSourceIp(String sourceIp) {
        this.sourceIp = sourceIp;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getFacility() {
        return facility;
    }

    public void setFacility(String facility) {
        this.facility = facility;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getNormalizedSeverity() {
        return normalizedSeverity;
    }

    public void setNormalizedSeverity(String normalizedSeverity) {
        this.normalizedSeverity = normalizedSeverity;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }

    public String getRaw() {
        return raw;
    }

    public void setRaw(String raw) {
        this.raw = raw;
    }

    public String getMlVerdict() {
        return mlVerdict;
    }

    public void setMlVerdict(String mlVerdict) {
        this.mlVerdict = mlVerdict;
    }

    public Double getMlScore() {
        return mlScore;
    }

    public void setMlScore(Double mlScore) {
        this.mlScore = mlScore;
    }

    public Map<String, Object> getFields() {
        return fields;
    }

    public void setFields(Map<String, Object> fields) {
        this.fields = fields;
    }
}