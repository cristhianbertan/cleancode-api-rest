package com.AgriPecu.AgriPecu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.AgriPecu.AgriPecu.client.OpenWeatherClient;
import com.AgriPecu.AgriPecu.model.ClimaAvaliacaoResponse;
import com.AgriPecu.AgriPecu.model.ClimaRequest;
import com.AgriPecu.AgriPecu.model.ClimaResponse;
import com.AgriPecu.AgriPecu.model.ConsultaClima;
import com.AgriPecu.AgriPecu.service.recomendacao.RecomendacaoService;
import com.AgriPecu.AgriPecu.service.recomendacao.RegraAragem;
import com.AgriPecu.AgriPecu.service.recomendacao.RegraColheita;
import com.AgriPecu.AgriPecu.service.recomendacao.RegraManejo;
import com.AgriPecu.AgriPecu.service.recomendacao.RegraPastoreio;
import com.AgriPecu.AgriPecu.service.recomendacao.RegraPlantio;
import com.AgriPecu.AgriPecu.service.recomendacao.RegraProducaoLeite;
import com.AgriPecu.AgriPecu.service.recomendacao.RegraPulverizacao;
import com.AgriPecu.AgriPecu.service.recomendacao.RegraReproducao;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.RestClientException;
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
        OpenWeatherClient client = new OpenWeatherClient(restTemplate, new ObjectMapper(),
                "chave-teste", "http://localhost/weather");
        RecomendacaoService recomendacaoService = new RecomendacaoService(List.of(
                new RegraColheita(), new RegraPlantio(), new RegraAragem(), new RegraPulverizacao(),
                new RegraPastoreio(), new RegraManejo(), new RegraReproducao(), new RegraProducaoLeite()));
        climaService = new ClimaService(client, recomendacaoService, new AvaliadorClima(), consultaClimaService);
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

    @ParameterizedTest(name = "pecuaria/{0} a {1}°C")
    @CsvSource(delimiter = '|', value = {
        "pasto             | 18.0 | céu limpo | Temperatura ideal para pastoreio.",
        "pastoreio         | 28.0 | céu limpo | Temperatura ideal para pastoreio.",
        "pasto             | 17.9 | céu limpo | Temperatura fora do ideal para pastoreio.",
        "pasto             | 30.0 | céu limpo | Temperatura fora do ideal para pastoreio.",
        "pasto             | 32.0 | céu limpo | Temperatura fora do ideal para pastoreio.",
        "pastoreio         | 32.1 | céu limpo | Temperatura alta. Estresse térmico possível. Reforçar hidratação.",
        "confinamento      | 28.0 | céu limpo | Temperatura adequada para manejo de animais.",
        "manejo            |  5.0 | céu limpo | Temperatura adequada para manejo de animais.",
        "manejo            | 28.1 | céu limpo | Alta temperatura. Prover sombra e água para os animais.",
        "reproducao        | 20.0 | céu limpo | Temperatura ideal para reprodução e parto.",
        "parto             | 28.0 | céu limpo | Temperatura ideal para reprodução e parto.",
        "reproducao        | 19.9 | céu limpo | Temperatura inadequada para reprodução. Pode afetar fertilidade.",
        "parto             | 28.1 | céu limpo | Temperatura inadequada para reprodução. Pode afetar fertilidade.",
        "leite             | 18.0 | céu limpo | Condições ideais para produção de leite.",
        "producao de leite | 25.0 | céu limpo | Condições ideais para produção de leite.",
        "leite             | 25.1 | céu limpo | Temperatura fora do ideal para alta produtividade leiteira.",
        "leite             | 30.0 | céu limpo | Temperatura fora do ideal para alta produtividade leiteira.",
        "leite             | 10.0 | céu limpo | Temperatura fora do ideal para alta produtividade leiteira.",
        "leite             | 30.1 | céu limpo | Temperatura alta. Redução na produção de leite esperada.",
        "colheita          | 25.0 | céu limpo | Atividade pecuária não reconhecida.",
    })
    void deveRecomendarParaPecuaria(String atividade, double temperatura, String descricao, String esperado) {
        ClimaResponse response = recomendar("pecuaria", atividade, temperatura, descricao);

        assertEquals(esperado, response.getRecomendacao());
    }

    @Test
    void deveIgnorarChuvaNaPecuaria() {
        ClimaResponse response = recomendar("pecuaria", "pasto", 20.0, "chuva forte");

        assertEquals("Temperatura ideal para pastoreio.", response.getRecomendacao());
    }

    @Test
    void deveResponderSemRecomendacaoParaTipoDesconhecido() {
        ClimaResponse response = recomendar("piscicultura", "colheita", 25.0, "céu limpo");

        assertEquals("Sem recomendação específica para essa atividade.", response.getRecomendacao());
    }

    @Test
    void deveResponderSemRecomendacaoQuandoTipoNaoInformado() {
        ClimaResponse response = recomendar(null, "colheita", 25.0, "céu limpo");

        assertEquals("Sem recomendação específica para essa atividade.", response.getRecomendacao());
    }

    @Test
    void deveResponderAtividadeNaoReconhecidaQuandoAtividadeNaoInformada() {
        ClimaResponse response = recomendar("agricultura", null, 25.0, "céu limpo");

        assertEquals("Atividade agrícola não reconhecida.", response.getRecomendacao());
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

    @ParameterizedTest(name = "avaliar {0}°C com \"{1}\"")
    @CsvSource(delimiter = '|', value = {
        "25.0 | céu limpo  | Clima favorável para atividades no campo.",
        "10.0 | céu limpo  | Clima favorável para atividades no campo.",
        "35.0 | nublado    | Clima favorável para atividades no campo.",
        "9.9  | céu limpo  | Clima desfavorável. Risco de interrupções no campo.",
        "35.1 | céu limpo  | Clima desfavorável. Risco de interrupções no campo.",
        "25.0 | chuva leve | Clima desfavorável. Risco de interrupções no campo.",
        "25.0 | tempestade | Clima desfavorável. Risco de interrupções no campo.",
    })
    void deveAvaliarClima(double temperatura, String descricao, String esperado) {
        climaAtual(temperatura, descricao);

        ClimaAvaliacaoResponse response = climaService.avaliarClima(CIDADE);

        assertEquals(CIDADE, response.getCidade());
        assertEquals(descricao + ", " + temperatura + "°C", response.getClima());
        assertEquals(esperado, response.getAvaliacao());
    }

    @Test
    void deveRegistrarAvaliacaoNoHistorico() {
        climaAtual(25.0, "céu limpo");

        climaService.avaliarClima(CIDADE);

        ArgumentCaptor<ConsultaClima> captor = ArgumentCaptor.forClass(ConsultaClima.class);
        verify(consultaClimaService).createConsulta(captor.capture());
        ConsultaClima salva = captor.getValue();
        assertEquals(CIDADE, salva.getCidade());
        assertEquals("céu limpo, 25.0°C", salva.getCondicoesAtuais());
        assertEquals("Clima favorável para atividades no campo.", salva.getAvaliacao());
        assertNull(salva.getTipo());
    }

    @Test
    void deveResponderIndisponivelQuandoApiFalhaNaRecomendacao() {
        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenThrow(new RestClientException("timeout"));

        ClimaResponse response = climaService.gerarRecomendacao(requisicao("agricultura", "colheita"));

        assertEquals("Indisponível", response.getCondicoesAtuais());
        assertEquals("Erro ao consultar dados climáticos: timeout", response.getRecomendacao());
        ArgumentCaptor<ConsultaClima> captor = ArgumentCaptor.forClass(ConsultaClima.class);
        verify(consultaClimaService).createConsulta(captor.capture());
        assertEquals("Indisponível", captor.getValue().getCondicoesAtuais());
        assertEquals("Erro ao consultar dados climáticos: timeout", captor.getValue().getAvaliacao());
    }

    @Test
    void deveResponderIndisponivelQuandoRespostaNaoTemDescricao() {
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn("{\"main\":{\"temp\":20.0}}");

        ClimaResponse response = climaService.gerarRecomendacao(requisicao("agricultura", "colheita"));

        assertEquals("Indisponível", response.getCondicoesAtuais());
        assertTrue(response.getRecomendacao().startsWith("Erro ao consultar dados climáticos"));
    }

    @Test
    void deveResponderIndisponivelQuandoApiFalhaNaAvaliacao() {
        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenThrow(new RestClientException("timeout"));

        ClimaAvaliacaoResponse response = climaService.avaliarClima(CIDADE);

        assertEquals("Indisponível", response.getClima());
        assertEquals("Erro ao consultar clima: timeout", response.getAvaliacao());
        ArgumentCaptor<ConsultaClima> captor = ArgumentCaptor.forClass(ConsultaClima.class);
        verify(consultaClimaService).createConsulta(captor.capture());
        assertEquals("Erro ao consultar clima: timeout", captor.getValue().getAvaliacao());
    }
}
