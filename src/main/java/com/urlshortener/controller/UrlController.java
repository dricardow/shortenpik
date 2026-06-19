package com.urlshortener.controller;

import com.urlshortener.api.RedirectApi;
import com.urlshortener.api.ShortenApi;
import com.urlshortener.api.StatsApi;
import com.urlshortener.api.UrlsApi;
import com.urlshortener.entity.UrlEntity;
import com.urlshortener.model.CreateShortUrlRequest;
import com.urlshortener.model.ShortUrlResponse;
import com.urlshortener.model.UpdateUrlRequest;
import com.urlshortener.model.UrlStatsResponse;
import com.urlshortener.service.UrlService;
import java.net.URI;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UrlController implements ShortenApi, RedirectApi, UrlsApi, StatsApi {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @Override
    public ResponseEntity<ShortUrlResponse> createShortUrl(CreateShortUrlRequest request) throws Exception {
        UrlEntity entity = urlService.createShortUrl(request.getUrl().toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(toShortUrlResponse(entity));
    }

    @Override
    public ResponseEntity<Void> redirectToUrl(String shortCode) throws Exception {
        UrlEntity entity = urlService.redirect(shortCode);
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(entity.getOriginalUrl()));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    @Override
    public ResponseEntity<List<ShortUrlResponse>> listUrls(Integer page, Integer size) throws Exception {
        List<UrlEntity> entities = urlService.listUrls(page, size);
        List<ShortUrlResponse> response = entities.stream()
                .map(this::toShortUrlResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<ShortUrlResponse> getUrlInfo(String shortCode) throws Exception {
        UrlEntity entity = urlService.getByShortCode(shortCode);
        return ResponseEntity.ok(toShortUrlResponse(entity));
    }

    @Override
    public ResponseEntity<Void> deleteUrl(String shortCode) throws Exception {
        urlService.deleteUrl(shortCode);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ShortUrlResponse> updateUrlDestination(String shortCode, UpdateUrlRequest request) throws Exception {
        UrlEntity entity = urlService.updateDestination(shortCode, request.getUrl().toString());
        return ResponseEntity.ok(toShortUrlResponse(entity));
    }

    @Override
    public ResponseEntity<UrlStatsResponse> getUrlStats(String shortCode) throws Exception {
        UrlEntity entity = urlService.getByShortCode(shortCode);
        OffsetDateTime createdAt = entity.getCreatedAt().atOffset(ZoneOffset.UTC);
        OffsetDateTime lastClickedAt = entity.getLastClickedAt() != null
                ? entity.getLastClickedAt().atOffset(ZoneOffset.UTC)
                : null;
        UrlStatsResponse stats = new UrlStatsResponse()
                .shortCode(entity.getShortCode())
                .originalUrl(URI.create(entity.getOriginalUrl()))
                .totalClicks(entity.getClicks())
                .createdAt(createdAt)
                .lastClickedAt(lastClickedAt);
        return ResponseEntity.ok(stats);
    }

    private ShortUrlResponse toShortUrlResponse(UrlEntity entity) {
        OffsetDateTime createdAt = entity.getCreatedAt().atOffset(ZoneOffset.UTC);
        return new ShortUrlResponse()
                .shortCode(entity.getShortCode())
                .originalUrl(URI.create(entity.getOriginalUrl()))
                .shortUrl(URI.create("http://localhost:8080/" + entity.getShortCode()))
                .clicks(entity.getClicks())
                .createdAt(createdAt);
    }
}
