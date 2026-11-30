package com.AgriPecu.AgriPecu.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

class OpenWeatherClientTest {

    private RestTemplate restTemplate;
    private OpenWeatherClient client;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        client = new OpenWeatherClient(restTemplate, new ObjectMapper(), "chave", "http://api/weather");
    }

    private void resposta(String json) {
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(json);
    }

    @Test
    void deveExtrairTemperaturaEDescricao() {
        resposta("{\"main\":{\"temp\":23.75},\"weather\":[{\"description\":\"nublado\"}]}");

        CondicaoClimatica condicao = client.buscarClimaAtual("Criciúma");

        assertEquals(23.75, condicao.temperatura());
        assertEquals("nublado", condicao.descricao());
        assertEquals("nublado, 23.75°C", condicao.resumo());
    }

    @Test
    void deveMontarUrlComParametrosDaApi() {
        resposta("{\"main\":{\"temp\":20.0},\"weather\":[{\"description\":\"nublado\"}]}");

        client.buscarClimaAtual("Tubarão");

        verify(restTemplate).getForObject(
                eq("http://api/weather?q=Tubarão&appid=chave&units=metric&lang=pt_br"), eq(String.class));
    }

    @Test
    void deveConverterFalhaHttpEmClimaIndisponivel() {
        RestClientException falha = new RestClientException("timeout");
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenThrow(falha);

        ClimaIndisponivelException erro = assertThrows(ClimaIndisponivelException.class,
                () -> client.buscarClimaAtual("Criciúma"));

        assertEquals("timeout", erro.getMessage());
        assertSame(falha, erro.getCause());
    }

    @Test
    void deveRecusarJsonInvalido() {
        resposta("isto não é json");

        assertThrows(ClimaIndisponivelException.class, () -> client.buscarClimaAtual("Criciúma"));
    }

    @Test
    void deveRecusarRespostaSemDescricaoDoTempo() {
        resposta("{\"main\":{\"temp\":20.0}}");

        assertThrows(ClimaIndisponivelException.class, () -> client.buscarClimaAtual("Criciúma"));
    }

    @Test
    void deveRecusarRespostaVazia() {
        resposta(null);

        assertThrows(ClimaIndisponivelException.class, () -> client.buscarClimaAtual("Criciúma"));
    }
}
