package com.AgriPecu.AgriPecu.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CacheConfig {

    private static final String CACHE_CONSULTAS = "consultasClima";

    private static final Duration EXPIRACAO = Duration.ofSeconds(60);
    private static final long TAMANHO_MAXIMO = 500;

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(CACHE_CONSULTAS);
        cacheManager.setCaffeine(caffeineConfig());
        return cacheManager;
    }

    Caffeine<Object, Object> caffeineConfig() {
        return Caffeine.newBuilder()
                .expireAfterWrite(EXPIRACAO)
                .maximumSize(TAMANHO_MAXIMO)
                .recordStats();
    }
}
