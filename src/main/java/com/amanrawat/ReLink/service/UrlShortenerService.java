package com.amanrawat.ReLink.service;

import com.amanrawat.ReLink.entity.UrlMapping;
import com.amanrawat.ReLink.repository.UrlMappingRepository;
import com.amanrawat.ReLink.dto.UrlDtos.ShortenUrlRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class UrlShortenerService {

    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SHORT_KEY_LENGTH = 7;
    private static final int MAX_RETRIES = 10;

    private final UrlMappingRepository urlMappingRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final Random random;

    public UrlShortenerService(UrlMappingRepository urlMappingRepository,
                               RedisTemplate<String, String> redisTemplate) {
        this.urlMappingRepository = urlMappingRepository;
        this.redisTemplate = redisTemplate;
        this.random = new Random();
    }

    @Transactional
    public String createShortUrl(ShortenUrlRequest request) {
        if (request.customKey() != null && !request.customKey().isEmpty()) {
            return createCustomUrl(request.longUrl(), request.customKey());
        } else {
            return createRandomUrl(request.longUrl());
        }
    }

    public Optional<String> getLongUrl(String shortKey) {
        // Cache-Aside Pattern: First check Redis cache
        String cachedUrl = redisTemplate.opsForValue().get(shortKey);

        if (cachedUrl != null) {
            // Cache hit - return immediately
            return Optional.of(cachedUrl);
        }

        // Cache miss - query the database
        Optional<UrlMapping> urlMapping = urlMappingRepository.findByShortKey(shortKey);

        if (urlMapping.isPresent()) {
            String longUrl = urlMapping.get().getLongUrl();
            // Write back to Redis cache without TTL
            redisTemplate.opsForValue().set(shortKey, longUrl);
            return Optional.of(longUrl);
        }

        return Optional.empty();
    }

    private String createCustomUrl(String longUrl, String customKey) {
        // Validate custom key length
        if (customKey.length() != SHORT_KEY_LENGTH) {
            throw new IllegalArgumentException("Custom key must be exactly " + SHORT_KEY_LENGTH + " characters long");
        }

        // Validate custom key contains only alphanumeric characters
        if (!customKey.matches("^[a-zA-Z0-9]+$")) {
            throw new IllegalArgumentException("Custom key must contain only letters and numbers");
        }

        if (urlMappingRepository.existsByShortKey(customKey)) {
            throw new IllegalArgumentException("Custom key already exists: " + customKey);
        }

        UrlMapping urlMapping = new UrlMapping(customKey, longUrl);
        saveUrlMapping(urlMapping);
        return customKey;
    }

    private String createRandomUrl(String longUrl) {
        int attempts = 0;

        while (attempts < MAX_RETRIES) {
            String shortKey = generateRandomKey();

            if (!urlMappingRepository.existsByShortKey(shortKey)) {
                UrlMapping urlMapping = new UrlMapping(shortKey, longUrl);
                saveUrlMapping(urlMapping);
                return shortKey;
            }

            attempts++;
        }

        throw new IllegalStateException("Failed to generate unique short key after " + MAX_RETRIES + " attempts");
    }

    private String generateRandomKey() {
        StringBuilder shortKey = new StringBuilder(SHORT_KEY_LENGTH);

        for (int i = 0; i < SHORT_KEY_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            shortKey.append(CHARACTERS.charAt(index));
        }

        return shortKey.toString();
    }

    private void saveUrlMapping(UrlMapping urlMapping) {
        urlMappingRepository.save(urlMapping);
    }
}