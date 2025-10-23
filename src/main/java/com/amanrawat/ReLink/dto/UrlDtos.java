package com.amanrawat.ReLink.dto;

import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.URL;

public final class UrlDtos {

    private UrlDtos() {
        // Utility class
    }

    public record ShortenUrlRequest(
            @NotEmpty(message = "Long URL cannot be empty")
            @URL(message = "Long URL must be a valid URL")
            String longUrl,
            String customKey
    ) {}

    public record ShortenUrlResponse(
            String shortUrl
    ) {}
}