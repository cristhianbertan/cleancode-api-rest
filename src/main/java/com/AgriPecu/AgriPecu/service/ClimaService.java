package com.AgriPecu.AgriPecu.service;

import com.AgriPecu.AgriPecu.client.ClimaIndisponivelException;
import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.client.OpenWeatherClient;
import com.AgriPecu.AgriPecu.model.*;
import com.AgriPecu.AgriPecu.service.recomendacao.RecomendacaoService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClimaService {

    private static final String INDISPONIVEL = "Indisponível";
    private static final String ERRO_RECOMENDACAO = "Erro ao consultar dados climáticos: ";
    private static final String ERRO_AVALIACAO = "Erro ao consultar clima: ";

    private static final double CAMPO_MINIMA = 10;
    private static final double CAMPO_MAXIMA = 35;

    private final OpenWeatherClient openWeatherClient;
    private final RecomendacaoService recomendacaoService;
    private final ConsultaClimaService consultaClimaService;

    public ClimaService(OpenWeatherClient openWeatherClient,
                        RecomendacaoService recomendacaoService,
                        ConsultaClimaService consultaClimaService) {
        this.openWeatherClient = openWeatherClient;
        this.recomendacaoService = recomendacaoService;
        this.consultaClimaService = consultaClimaService;
    }

    public ClimaResponse gerarRecomendacao(ClimaRequest request) {
        String cidade = request.getCidade();
        String tipo = request.getTipo();
        String atividade = request.getAtividade();

        CondicaoClimatica clima;
        try {
            clima = openWeatherClient.buscarClimaAtual(cidade);
        } catch (ClimaIndisponivelException e) {
            String erro = registrarIndisponibilidade(cidade, ERRO_RECOMENDACAO + e.getMessage());
            return new ClimaResponse(cidade, INDISPONIVEL, erro);
        }

        String condicoesAtuais = clima.resumo();
        String recomendacao = recomendacaoService.recomendar(tipo, atividade, clima);

        ConsultaClima novaConsulta = new ConsultaClima(cidade, tipo, atividade, recomendacao, condicoesAtuais);
        consultaClimaService.createConsulta(novaConsulta);
        return new ClimaResponse(cidade, condicoesAtuais, recomendacao);
    }

    private String registrarIndisponibilidade(String cidade, String mensagemErro) {
        consultaClimaService.createConsulta(new ConsultaClima(cidade, INDISPONIVEL, mensagemErro));
        return mensagemErro;
    }

    public List<ConsultaClima> getHistorico() {
        return consultaClimaService.getAllConsultas();
    }
    public ClimaAvaliacaoResponse avaliarClima(String cidade) {
        CondicaoClimatica condicaoClimatica;
        try {
            condicaoClimatica = openWeatherClient.buscarClimaAtual(cidade);
        } catch (ClimaIndisponivelException e) {
            String erro = registrarIndisponibilidade(cidade, ERRO_AVALIACAO + e.getMessage());
            return new ClimaAvaliacaoResponse(cidade, INDISPONIVEL, erro);
        }

        double temp = condicaoClimatica.temperatura();
        String condicao = condicaoClimatica.descricao();
        String clima = condicaoClimatica.resumo();

        String avaliacao;

        if (condicao.contains("chuva") || condicao.contains("tempestade") || temp > CAMPO_MAXIMA || temp < CAMPO_MINIMA) {
            avaliacao = "Clima desfavorável. Risco de interrupções no campo.";
        } else {
            avaliacao = "Clima favorável para atividades no campo.";
        }

        ConsultaClima novaAvaliacao = new ConsultaClima(cidade, clima, avaliacao);
        consultaClimaService.createConsulta(novaAvaliacao);

        return new ClimaAvaliacaoResponse(cidade, clima, avaliacao);
    }
}