package com.urlshortener.service;

import com.urlshortener.entity.UrlEntity;
import com.urlshortener.repository.UrlRepository;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class UrlService {

    private static final String BASE62 = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 7;
    private static final int MAX_ATTEMPTS = 10;

    private final SecureRandom random = new SecureRandom();
    private final UrlRepository urlRepository;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    public UrlEntity createShortUrl(String originalUrl) {
        String shortCode = generateUniqueCode();
        UrlEntity entity = new UrlEntity(shortCode, originalUrl);
        return urlRepository.save(entity);
    }

    public UrlEntity getByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
    }

    public UrlEntity redirect(String shortCode) {
        UrlEntity entity = getByShortCode(shortCode);
        entity.incrementClicks();
        return urlRepository.save(entity);
    }

    public List<UrlEntity> listUrls(int page, int size) {
        return urlRepository.findAll(PageRequest.of(page, size)).getContent();
    }

    public UrlEntity updateDestination(String shortCode, String newUrl) {
        UrlEntity entity = getByShortCode(shortCode);
        entity.setOriginalUrl(newUrl);
        return urlRepository.save(entity);
    }

    public void deleteUrl(String shortCode) {
        UrlEntity entity = getByShortCode(shortCode);
        urlRepository.delete(entity);
    }

    private String generateUniqueCode() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            String code = generateRandomCode();
            if (!urlRepository.existsByShortCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("No se pudo generar un código único después de " + MAX_ATTEMPTS + " intentos");
    }

    private String generateRandomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(BASE62.charAt(random.nextInt(BASE62.length())));
        }
        return sb.toString();
    }
}
