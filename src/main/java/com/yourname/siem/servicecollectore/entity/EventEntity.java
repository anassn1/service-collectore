package com.yourname.siem.servicecollectore.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "events")
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private Instant receivedAt;

    @Column(nullable = false)
    private Instant eventTime;

    private String sourceIp;
    private String sourceType;
    private String vendor;
    private String product;
    private String facility;

    // Sévérité brute envoyée par la source (FortiGate, etc.)
    private String severity;

    // Sévérité normalisée par ton SIEM
    private String normalizedSeverity;

    private String eventType;

    @Column(columnDefinition = "text")
    private String raw;

    // jsonb in Postgres (tu pourras passer en jsonb plus tard si besoin)
    @Column(name = "fields", columnDefinition = "text")
    private String fieldsJson;

    // Verdict ML : NORMAL / ANOMALY / ATTACK
    private String mlVerdict;

    // Score ML (Double)
    private Double mlScore;

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public Instant getReceivedAt() { return receivedAt; }

    public void setReceivedAt(Instant receivedAt) { this.receivedAt = receivedAt; }

    public Instant getEventTime() { return eventTime; }

    public void setEventTime(Instant eventTime) { this.eventTime = eventTime; }

    public String getSourceIp() { return sourceIp; }

    public void setSourceIp(String sourceIp) { this.sourceIp = sourceIp; }

    public String getSourceType() { return sourceType; }

    public void setSourceType(String sourceType) { this.sourceType = sourceType; }

    public String getVendor() { return vendor; }

    public void setVendor(String vendor) { this.vendor = vendor; }

    public String getProduct() { return product; }

    public void setProduct(String product) { this.product = product; }

    public String getFacility() { return facility; }

    public void setFacility(String facility) { this.facility = facility; }

    public String getSeverity() { return severity; }

    public void setSeverity(String severity) { this.severity = severity; }

    public String getNormalizedSeverity() { return normalizedSeverity; }

    public void setNormalizedSeverity(String normalizedSeverity) { this.normalizedSeverity = normalizedSeverity; }

    public String getEventType() { return eventType; }

    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getRaw() { return raw; }

    public void setRaw(String raw) { this.raw = raw; }

    public String getFieldsJson() { return fieldsJson; }

    public void setFieldsJson(String fieldsJson) { this.fieldsJson = fieldsJson; }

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
}