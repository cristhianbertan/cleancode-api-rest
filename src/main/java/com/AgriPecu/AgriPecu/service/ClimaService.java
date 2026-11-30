package com.AgriPecu.AgriPecu.service;

import com.AgriPecu.AgriPecu.client.ClimaIndisponivelException;
import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.client.OpenWeatherClient;
import com.AgriPecu.AgriPecu.domain.Atividade;
import com.AgriPecu.AgriPecu.domain.FaixaTemperatura;
import com.AgriPecu.AgriPecu.domain.TipoProducao;
import com.AgriPecu.AgriPecu.model.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClimaService {

    private static final String INDISPONIVEL = "Indisponível";
    private static final String ERRO_RECOMENDACAO = "Erro ao consultar dados climáticos: ";
    private static final String ERRO_AVALIACAO = "Erro ao consultar clima: ";
    private static final String AGRICOLA_NAO_RECONHECIDA = "Atividade agrícola não reconhecida.";
    private static final String PECUARIA_NAO_RECONHECIDA = "Atividade pecuária não reconhecida.";
    private static final String SEM_RECOMENDACAO = "Sem recomendação específica para essa atividade.";

    private static final FaixaTemperatura COLHEITA_IDEAL = FaixaTemperatura.fechada(20, 30);
    private static final double PLANTIO_MINIMA = 10;
    private static final FaixaTemperatura PLANTIO_IDEAL = FaixaTemperatura.fechada(18, 30);
    private static final FaixaTemperatura PLANTIO_ACEITAVEL = FaixaTemperatura.semiAberta(15, 18);
    private static final double PLANTIO_MAXIMA = 35;
    private static final FaixaTemperatura ARAGEM_IDEAL = FaixaTemperatura.fechada(20, 30);
    private static final double PULVERIZACAO_MAXIMA = 30;
    private static final FaixaTemperatura PASTOREIO_IDEAL = FaixaTemperatura.fechada(18, 28);
    private static final double PASTOREIO_ESTRESSE_TERMICO = 32;
    private static final double MANEJO_MAXIMA = 28;
    private static final FaixaTemperatura REPRODUCAO_IDEAL = FaixaTemperatura.fechada(20, 28);
    private static final FaixaTemperatura LEITE_IDEAL = FaixaTemperatura.fechada(18, 25);
    private static final double LEITE_QUEDA_PRODUCAO = 30;
    private static final double CAMPO_MINIMA = 10;
    private static final double CAMPO_MAXIMA = 35;

    private final OpenWeatherClient openWeatherClient;
    private final ConsultaClimaService consultaClimaService;

    public ClimaService(OpenWeatherClient openWeatherClient, ConsultaClimaService consultaClimaService) {
        this.openWeatherClient = openWeatherClient;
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
        String recomendacao = gerarTextoRecomendacao(clima.temperatura(), clima.descricao(), tipo, atividade);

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
    private String gerarTextoRecomendacao(double temp, String condicao, String tipo, String atividade) {
        Optional<TipoProducao> tipoProducao = TipoProducao.de(tipo);
        if (tipoProducao.isEmpty()) {
            return SEM_RECOMENDACAO;
        }
        switch (tipoProducao.get()) {
            case AGRICULTURA:
                return gerarRecomendacaoAgricultura(temp, condicao, atividade);
            case PECUARIA:
                return gerarRecomendacaoPecuaria(temp, atividade);
            default:
                return SEM_RECOMENDACAO;
        }
    }

    private String gerarRecomendacaoAgricultura(double temp, String condicao, String atividade) {
        Optional<Atividade> atividadeAgricola = Atividade.de(TipoProducao.AGRICULTURA, atividade);
        if (atividadeAgricola.isEmpty()) {
            return AGRICOLA_NAO_RECONHECIDA;
        }
        switch (atividadeAgricola.get()) {
            case COLHEITA:
                if (condicao.toLowerCase().contains("chuva")) {
                    return "Adiar colheita. Previsão de chuva pode prejudicar a qualidade.";
                } else if (COLHEITA_IDEAL.contem(temp)) {
                    return "Clima ideal para colheita. Aproveite o tempo seco.";
                } else {
                    return "Temperatura fora do ideal para colheita. Avaliar riscos.";
                }

            case PLANTIO:
                if (temp < PLANTIO_MINIMA) {
                    return "Muito frio para plantio. Risco alto de prejudicar germinação.";
                } else if (PLANTIO_IDEAL.contem(temp)) {
                    return "Condições ideais para plantio. Culturas recomendadas: Milho, Feijão, Soja.";
                } else if (PLANTIO_ACEITAVEL.contem(temp)) {
                    return "Temperatura aceitável para plantio. Recomendado: Trigo.";
                } else if (temp > PLANTIO_MAXIMA) {
                    return "Temperatura muito alta. Risco de queimar mudas.";
                } else {
                    return "Temperatura fora do ideal. Avaliar cultura específica.";
                }

            case ARAGEM:
                if (ARAGEM_IDEAL.contem(temp)) {
                    return "Temperatura adequada para preparo do solo. Verifique umidade do solo.";
                } else {
                    return "Temperatura fora do ideal para aragem. Aguardar melhores condições.";
                }

            case PULVERIZACAO:
                if (temp < PULVERIZACAO_MAXIMA) {
                    return "Boa temperatura para pulverização. Evite dias com vento forte.";
                } else {
                    return "Evitar pulverização. Temperatura alta pode causar evaporação e deriva.";
                }

            default:
                return AGRICOLA_NAO_RECONHECIDA;
        }
    }

    private String gerarRecomendacaoPecuaria(double temp, String atividade) {
        Optional<Atividade> atividadePecuaria = Atividade.de(TipoProducao.PECUARIA, atividade);
        if (atividadePecuaria.isEmpty()) {
            return PECUARIA_NAO_RECONHECIDA;
        }
        switch (atividadePecuaria.get()) {
            case PASTOREIO:
                if (PASTOREIO_IDEAL.contem(temp)) {
                    return "Temperatura ideal para pastoreio.";
                } else if (temp > PASTOREIO_ESTRESSE_TERMICO) {
                    return "Temperatura alta. Estresse térmico possível. Reforçar hidratação.";
                } else {
                    return "Temperatura fora do ideal para pastoreio.";
                }
            case MANEJO:
                if (temp <= MANEJO_MAXIMA) {
                    return "Temperatura adequada para manejo de animais.";
                } else {
                    return "Alta temperatura. Prover sombra e água para os animais.";
                }

            case REPRODUCAO:
                if (REPRODUCAO_IDEAL.contem(temp)) {
                    return "Temperatura ideal para reprodução e parto.";
                } else {
                    return "Temperatura inadequada para reprodução. Pode afetar fertilidade.";
                }

            case PRODUCAO_LEITE:
                if (LEITE_IDEAL.contem(temp)) {
                    return "Condições ideais para produção de leite.";
                } else if (temp > LEITE_QUEDA_PRODUCAO) {
                    return "Temperatura alta. Redução na produção de leite esperada.";
                } else {
                    return "Temperatura fora do ideal para alta produtividade leiteira.";
                }

            default:
                return PECUARIA_NAO_RECONHECIDA;
        }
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