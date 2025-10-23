package com.amanrawat.ReLink.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "url_mappings")
public class UrlMapping {

    @Id
    @Column(name = "short_key", nullable = false)
    private String shortKey;

    @Column(name = "long_url", nullable = false, columnDefinition = "TEXT")
    private String longUrl;

    public UrlMapping() {
    }

    public UrlMapping(String shortKey, String longUrl) {
        this.shortKey = shortKey;
        this.longUrl = longUrl;
    }

    public String getShortKey() {
        return shortKey;
    }

    public void setShortKey(String shortKey) {
        this.shortKey = shortKey;
    }

    public String getLongUrl() {
        return longUrl;
    }

    public void setLongUrl(String longUrl) {
        this.longUrl = longUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UrlMapping that = (UrlMapping) o;
        return Objects.equals(shortKey, that.shortKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shortKey);
    }

    @Override
    public String toString() {
        return "UrlMapping{" +
                "shortKey='" + shortKey + '\'' +
                ", longUrl='" + longUrl + '\'' +
                '}';
    }
}