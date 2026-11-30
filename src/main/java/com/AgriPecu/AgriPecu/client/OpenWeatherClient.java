package com.AgriPecu.AgriPecu.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/** Cliente da API de clima atual do OpenWeather. */
@Component
public class OpenWeatherClient {

    private static final String FORMATO_URL = "%s?q=%s&appid=%s&units=metric&lang=pt_br";

    private final RestTemplate restTemplate;
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String apiUrl;

    public OpenWeatherClient(RestTemplate restTemplate,
                             ObjectMapper mapper,
                             @Value("${openweather.api.key}") String apiKey,
                             @Value("${openweather.api.url}") String apiUrl) {
        this.restTemplate = restTemplate;
        this.mapper = mapper;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
    }

    /**
     * Consulta o clima atual da cidade.
     *
     * @throws ClimaIndisponivelException se a API falhar ou devolver uma resposta inválida
     */
    public CondicaoClimatica buscarClimaAtual(String cidade) {
        String url = String.format(FORMATO_URL, apiUrl, cidade, apiKey);
        try {
            String json = restTemplate.getForObject(url, String.class);
            if (json == null) {
                throw new ClimaIndisponivelException("resposta vazia do OpenWeather");
            }
            return extrairCondicao(mapper.readTree(json));
        } catch (RestClientException | JsonProcessingException e) {
            throw new ClimaIndisponivelException(e.getMessage(), e);
        }
    }

    private CondicaoClimatica extrairCondicao(JsonNode raiz) {
        JsonNode tempo = raiz.path("weather").path(0);
        if (tempo.isMissingNode()) {
            throw new ClimaIndisponivelException("resposta do OpenWeather sem descrição do tempo");
        }
        double temperatura = raiz.path("main").path("temp").asDouble();
        return new CondicaoClimatica(temperatura, tempo.path("description").asText());
    }
}
