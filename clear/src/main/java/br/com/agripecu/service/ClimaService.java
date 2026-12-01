package br.com.agripecu.service;

import br.com.agripecu.client.ClimaIndisponivelException;
import br.com.agripecu.client.CondicaoClimatica;
import br.com.agripecu.client.OpenWeatherClient;
import br.com.agripecu.dto.ClimaAvaliacaoResponse;
import br.com.agripecu.dto.ClimaRequest;
import br.com.agripecu.dto.ClimaResponse;
import br.com.agripecu.model.ConsultaClima;
import br.com.agripecu.service.recomendacao.RecomendacaoService;
import org.springframework.stereotype.Service;

@Service
public class ClimaService {

    private static final String INDISPONIVEL = "Indisponível";
    private static final String ERRO_RECOMENDACAO = "Erro ao consultar dados climáticos: ";
    private static final String ERRO_AVALIACAO = "Erro ao consultar clima: ";

    private final OpenWeatherClient openWeatherClient;
    private final RecomendacaoService recomendacaoService;
    private final AvaliadorClima avaliadorClima;
    private final ConsultaClimaService consultaClimaService;

    public ClimaService(OpenWeatherClient openWeatherClient,
                        RecomendacaoService recomendacaoService,
                        AvaliadorClima avaliadorClima,
                        ConsultaClimaService consultaClimaService) {
        this.openWeatherClient = openWeatherClient;
        this.recomendacaoService = recomendacaoService;
        this.avaliadorClima = avaliadorClima;
        this.consultaClimaService = consultaClimaService;
    }

    public ClimaResponse gerarRecomendacao(ClimaRequest request) {
        String cidade = request.cidade();
        String tipo = request.tipo();
        String atividade = request.atividade();

        CondicaoClimatica clima;
        try {
            clima = openWeatherClient.buscarClimaAtual(cidade);
        } catch (ClimaIndisponivelException e) {
            String erro = registrarIndisponibilidade(cidade, ERRO_RECOMENDACAO + e.getMessage());
            return new ClimaResponse(cidade, INDISPONIVEL, erro);
        }

        String condicoesAtuais = clima.resumo();
        String recomendacao = recomendacaoService.recomendar(tipo, atividade, clima);

        ConsultaClima novaConsulta =
                ConsultaClima.deRecomendacao(cidade, tipo, atividade, recomendacao, condicoesAtuais);
        consultaClimaService.createConsulta(novaConsulta);
        return new ClimaResponse(cidade, condicoesAtuais, recomendacao);
    }

    private String registrarIndisponibilidade(String cidade, String mensagemErro) {
        consultaClimaService.createConsulta(ConsultaClima.deAvaliacao(cidade, INDISPONIVEL, mensagemErro));
        return mensagemErro;
    }

    public ClimaAvaliacaoResponse avaliarClima(String cidade) {
        CondicaoClimatica condicaoClimatica;
        try {
            condicaoClimatica = openWeatherClient.buscarClimaAtual(cidade);
        } catch (ClimaIndisponivelException e) {
            String erro = registrarIndisponibilidade(cidade, ERRO_AVALIACAO + e.getMessage());
            return new ClimaAvaliacaoResponse(cidade, INDISPONIVEL, erro);
        }

        String clima = condicaoClimatica.resumo();
        String avaliacao = avaliadorClima.avaliar(condicaoClimatica);

        ConsultaClima novaAvaliacao = ConsultaClima.deAvaliacao(cidade, clima, avaliacao);
        consultaClimaService.createConsulta(novaAvaliacao);

        return new ClimaAvaliacaoResponse(cidade, clima, avaliacao);
    }
}