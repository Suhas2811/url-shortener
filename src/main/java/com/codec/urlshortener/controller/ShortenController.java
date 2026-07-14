package com.codec.urlshortener.controller;

import com.codec.urlshortener.dto.AnalyticsResponse;
import com.codec.urlshortener.dto.ShortenRequest;
import com.codec.urlshortener.dto.ShortenResponse;
import com.codec.urlshortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ShortenController {

    private final UrlShortenerService service;

    public ShortenController(UrlShortenerService service) {
        this.service = service;
    }

    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponse> shorten(@Valid @RequestBody ShortenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.shorten(request.getOriginalUrl()));
    }

    @GetMapping("/analytics/{shortCode}")
    public ResponseEntity<AnalyticsResponse> analytics(@PathVariable String shortCode) {
        return ResponseEntity.ok(service.getAnalytics(shortCode));
    }

    @GetMapping("/analytics")
    public ResponseEntity<List<AnalyticsResponse>> allAnalytics() {
        return ResponseEntity.ok(service.getAllAnalytics());
    }
}
