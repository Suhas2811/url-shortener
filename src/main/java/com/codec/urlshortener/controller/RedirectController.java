package com.codec.urlshortener.controller;

import com.codec.urlshortener.service.UrlShortenerService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URI;

@Controller
public class RedirectController {

    private final UrlShortenerService service;

    public RedirectController(UrlShortenerService service) {
        this.service = service;
    }

    /**
     * Redirects a short code to its original destination and records a click.
     */
    @GetMapping("/{shortCode:[0-9a-zA-Z]{1,10}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = service.resolveAndTrackClick(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .build();
    }

    /**
     * Simple analytics dashboard listing every shortened URL and its click count.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("links", service.getAllAnalytics());
        return "analytics";
    }
}
