package com.codec.urlshortener.service;

import com.codec.urlshortener.dto.AnalyticsResponse;
import com.codec.urlshortener.dto.ShortenResponse;
import com.codec.urlshortener.exception.UrlNotFoundException;
import com.codec.urlshortener.model.UrlMapping;
import com.codec.urlshortener.repository.UrlMappingRepository;
import com.codec.urlshortener.util.Base62Encoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UrlShortenerService {

    private final UrlMappingRepository repository;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlShortenerService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    public ShortenResponse shorten(String originalUrl) {
        // Reuse an existing short code if this URL was already shortened.
        return repository.findByOriginalUrl(originalUrl)
                .map(this::toShortenResponse)
                .orElseGet(() -> createNewMapping(originalUrl));
    }

    private ShortenResponse createNewMapping(String originalUrl) {
        UrlMapping mapping = new UrlMapping(originalUrl, "TEMP");
        mapping = repository.save(mapping); // flush to get generated id

        String code = Base62Encoder.encode(mapping.getId());
        // Extremely unlikely, but guard against collisions from manual data.
        while (repository.existsByShortCode(code)) {
            code = Base62Encoder.encode(mapping.getId() + repository.count() + 1);
        }
        mapping.setShortCode(code);
        return toShortenResponse(mapping);
    }

    /**
     * Resolves a short code to its original URL and increments the click counter
     * in a single transaction (used by the redirect endpoint).
     */
    public String resolveAndTrackClick(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("No URL found for short code: " + shortCode));
        mapping.incrementClicks();
        return mapping.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("No URL found for short code: " + shortCode));
        return AnalyticsResponse.from(mapping);
    }

    @Transactional(readOnly = true)
    public List<AnalyticsResponse> getAllAnalytics() {
        return repository.findAll().stream()
                .map(AnalyticsResponse::from)
                .collect(Collectors.toList());
    }

    private ShortenResponse toShortenResponse(UrlMapping mapping) {
        return new ShortenResponse(mapping.getOriginalUrl(), mapping.getShortCode(), baseUrl + "/" + mapping.getShortCode());
    }
}
