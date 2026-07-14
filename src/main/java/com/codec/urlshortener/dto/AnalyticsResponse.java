package com.codec.urlshortener.dto;

import com.codec.urlshortener.model.UrlMapping;

import java.time.LocalDateTime;

public class AnalyticsResponse {

    private String shortCode;
    private String originalUrl;
    private long clickCount;
    private LocalDateTime createdAt;

    public static AnalyticsResponse from(UrlMapping m) {
        AnalyticsResponse r = new AnalyticsResponse();
        r.shortCode = m.getShortCode();
        r.originalUrl = m.getOriginalUrl();
        r.clickCount = m.getClickCount();
        r.createdAt = m.getCreatedAt();
        return r;
    }

    public String getShortCode() { return shortCode; }
    public String getOriginalUrl() { return originalUrl; }
    public long getClickCount() { return clickCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
