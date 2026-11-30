package com.AgriPecu.AgriPecu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.AgriPecu.AgriPecu.model.ClimaRequest;
import com.AgriPecu.AgriPecu.model.ClimaResponse;
import com.AgriPecu.AgriPecu.model.ConsultaClima;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

/**
 * Testes de caracterização do ClimaService: registram o comportamento atual
 * (inclusive os textos exatos) para servir de rede de segurança na refatoração.
 */
class ClimaServiceTest {

    private static final String CIDADE = "Criciúma";

    private RestTemplate restTemplate;
    private ConsultaClimaService consultaClimaService;
    private ClimaService climaService;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        consultaClimaService = mock(ConsultaClimaService.class);
        climaService = new ClimaService();
        ReflectionTestUtils.setField(climaService, "restTemplate", restTemplate);
        ReflectionTestUtils.setField(climaService, "consultaClimaService", consultaClimaService);
        ReflectionTestUtils.setField(climaService, "apiKey", "chave-teste");
        ReflectionTestUtils.setField(climaService, "apiUrl", "http://localhost/weather");
    }

    private void climaAtual(double temperatura, String descricao) {
        String json = "{\"main\":{\"temp\":" + temperatura + "},"
                + "\"weather\":[{\"description\":\"" + descricao + "\"}]}";
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(json);
    }

    private static ClimaRequest requisicao(String tipo, String atividade) {
        ClimaRequest request = new ClimaRequest();
        request.setCidade(CIDADE);
        request.setTipo(tipo);
        request.setAtividade(atividade);
        return request;
    }

    private ClimaResponse recomendar(String tipo, String atividade, double temperatura, String descricao) {
        climaAtual(temperatura, descricao);
        return climaService.gerarRecomendacao(requisicao(tipo, atividade));
    }

    @ParameterizedTest(name = "agricultura/{0} a {1}°C com \"{2}\"")
    @CsvSource(delimiter = '|', value = {
        "colheita        | 25.0 | céu limpo     | Clima ideal para colheita. Aproveite o tempo seco.",
        "colheita        | 20.0 | nublado       | Clima ideal para colheita. Aproveite o tempo seco.",
        "colheita        | 30.0 | nublado       | Clima ideal para colheita. Aproveite o tempo seco.",
        "colheita        | 19.9 | nublado       | Temperatura fora do ideal para colheita. Avaliar riscos.",
        "colheita        | 30.1 | nublado       | Temperatura fora do ideal para colheita. Avaliar riscos.",
        "colheita        | 25.0 | chuva leve    | Adiar colheita. Previsão de chuva pode prejudicar a qualidade.",
        "colheita        | 25.0 | Chuva Forte   | Adiar colheita. Previsão de chuva pode prejudicar a qualidade.",
        "plantio         |  5.0 | céu limpo     | Muito frio para plantio. Risco alto de prejudicar germinação.",
        "plantio         |  9.9 | céu limpo     | Muito frio para plantio. Risco alto de prejudicar germinação.",
        "plantio         | 10.0 | céu limpo     | Temperatura fora do ideal. Avaliar cultura específica.",
        "plantio         | 15.0 | céu limpo     | Temperatura aceitável para plantio. Recomendado: Trigo.",
        "plantio         | 17.9 | céu limpo     | Temperatura aceitável para plantio. Recomendado: Trigo.",
        "plantio         | 18.0 | céu limpo     | Condições ideais para plantio. Culturas recomendadas: Milho, Feijão, Soja.",
        "plantio         | 30.0 | céu limpo     | Condições ideais para plantio. Culturas recomendadas: Milho, Feijão, Soja.",
        "plantio         | 32.0 | céu limpo     | Temperatura fora do ideal. Avaliar cultura específica.",
        "plantio         | 35.0 | céu limpo     | Temperatura fora do ideal. Avaliar cultura específica.",
        "plantio         | 35.1 | céu limpo     | Temperatura muito alta. Risco de queimar mudas.",
        "aragem          | 25.0 | céu limpo     | Temperatura adequada para preparo do solo. Verifique umidade do solo.",
        "preparo do solo | 20.0 | céu limpo     | Temperatura adequada para preparo do solo. Verifique umidade do solo.",
        "aragem          | 30.1 | céu limpo     | Temperatura fora do ideal para aragem. Aguardar melhores condições.",
        "aragem          | 19.0 | céu limpo     | Temperatura fora do ideal para aragem. Aguardar melhores condições.",
        "pulverizacao    | 29.9 | céu limpo     | Boa temperatura para pulverização. Evite dias com vento forte.",
        "pulverizacao    | 30.0 | céu limpo     | Evitar pulverização. Temperatura alta pode causar evaporação e deriva.",
        "irrigacao       | 25.0 | céu limpo     | Atividade agrícola não reconhecida.",
    })
    void deveRecomendarParaAgricultura(String atividade, double temperatura, String descricao, String esperado) {
        ClimaResponse response = recomendar("agricultura", atividade, temperatura, descricao);

        assertEquals(CIDADE, response.getCidade());
        assertEquals(descricao + ", " + temperatura + "°C", response.getCondicoesAtuais());
        assertEquals(esperado, response.getRecomendacao());
    }

    @Test
    void deveIgnorarMaiusculasNoTipoENaAtividade() {
        ClimaResponse response = recomendar("AGRICULTURA", "Colheita", 25.0, "céu limpo");

        assertEquals("Clima ideal para colheita. Aproveite o tempo seco.", response.getRecomendacao());
    }

    @Test
    void deveRegistrarConsultaDeRecomendacaoNoHistorico() {
        recomendar("agricultura", "colheita", 25.0, "céu limpo");

        ArgumentCaptor<ConsultaClima> captor = ArgumentCaptor.forClass(ConsultaClima.class);
        verify(consultaClimaService).createConsulta(captor.capture());
        ConsultaClima salva = captor.getValue();
        assertEquals(CIDADE, salva.getCidade());
        assertEquals("agricultura", salva.getTipo());
        assertEquals("colheita", salva.getAtividade());
        assertEquals("céu limpo, 25.0°C", salva.getCondicoesAtuais());
        assertEquals("Clima ideal para colheita. Aproveite o tempo seco.", salva.getRecomendacao());
    }

    @Test
    void deveMontarUrlComCidadeChaveEUnidadesMetricas() {
        recomendar("agricultura", "colheita", 25.0, "céu limpo");

        verify(restTemplate).getForObject(
                eq("http://localhost/weather?q=" + CIDADE + "&appid=chave-teste&units=metric&lang=pt_br"),
                eq(String.class));
    }
}
