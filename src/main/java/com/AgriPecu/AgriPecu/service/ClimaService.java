package com.AgriPecu.AgriPecu.service;

import com.AgriPecu.AgriPecu.client.ClimaIndisponivelException;
import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.client.OpenWeatherClient;
import com.AgriPecu.AgriPecu.model.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClimaService {

    private static final String INDISPONIVEL = "Indisponível";
    private static final String ERRO_RECOMENDACAO = "Erro ao consultar dados climáticos: ";
    private static final String ERRO_AVALIACAO = "Erro ao consultar clima: ";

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
        switch (tipo.toLowerCase()) {
            case "agricultura":
                return gerarRecomendacaoAgricultura(temp, condicao, atividade);

            case "pecuaria":
                return gerarRecomendacaoPecuaria(temp, atividade);
            default:
                return "Sem recomendação específica para essa atividade.";
        }
    }

    private String gerarRecomendacaoAgricultura(double temp, String condicao, String atividade) {
        switch (atividade.toLowerCase()) {
            case "colheita":
                if (condicao.toLowerCase().contains("chuva")) {
                    return "Adiar colheita. Previsão de chuva pode prejudicar a qualidade.";
                } else if (temp >= 20 && temp <= 30) {
                    return "Clima ideal para colheita. Aproveite o tempo seco.";
                } else {
                    return "Temperatura fora do ideal para colheita. Avaliar riscos.";
                }

            case "plantio":
                if (temp < 10) {
                    return "Muito frio para plantio. Risco alto de prejudicar germinação.";
                } else if (temp >= 18 && temp <= 30) {
                    return "Condições ideais para plantio. Culturas recomendadas: Milho, Feijão, Soja.";
                } else if (temp >= 15 && temp < 18) {
                    return "Temperatura aceitável para plantio. Recomendado: Trigo.";
                } else if (temp > 35) {
                    return "Temperatura muito alta. Risco de queimar mudas.";
                } else {
                    return "Temperatura fora do ideal. Avaliar cultura específica.";
                }

            case "aragem":
            case "preparo do solo":
                if (temp >= 20 && temp <= 30) {
                    return "Temperatura adequada para preparo do solo. Verifique umidade do solo.";
                } else {
                    return "Temperatura fora do ideal para aragem. Aguardar melhores condições.";
                }

            case "pulverizacao":
                if (temp < 30) {
                    return "Boa temperatura para pulverização. Evite dias com vento forte.";
                } else {
                    return "Evitar pulverização. Temperatura alta pode causar evaporação e deriva.";
                }

            default:
                return "Atividade agrícola não reconhecida.";
        }
    }

    private String gerarRecomendacaoPecuaria(double temp, String atividade) {
        switch (atividade.toLowerCase()) {
            case "pasto":
            case "pastoreio":
                if (temp >= 18 && temp <= 28) {
                    return "Temperatura ideal para pastoreio.";
                } else if (temp > 32) {
                    return "Temperatura alta. Estresse térmico possível. Reforçar hidratação.";
                } else {
                    return "Temperatura fora do ideal para pastoreio.";
                }
            case "confinamento":
            case "manejo":
                if (temp <= 28) {
                    return "Temperatura adequada para manejo de animais.";
                } else {
                    return "Alta temperatura. Prover sombra e água para os animais.";
                }

            case "reproducao":
            case "parto":
                if (temp >= 20 && temp <= 28) {
                    return "Temperatura ideal para reprodução e parto.";
                } else {
                    return "Temperatura inadequada para reprodução. Pode afetar fertilidade.";
                }

            case "leite":
            case "producao de leite":
                if (temp >= 18 && temp <= 25) {
                    return "Condições ideais para produção de leite.";
                } else if (temp > 30) {
                    return "Temperatura alta. Redução na produção de leite esperada.";
                } else {
                    return "Temperatura fora do ideal para alta produtividade leiteira.";
                }

            default:
                return "Atividade pecuária não reconhecida.";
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

        if (condicao.contains("chuva") || condicao.contains("tempestade") || temp > 35 || temp < 10) {
            avaliacao = "Clima desfavorável. Risco de interrupções no campo.";
        } else {
            avaliacao = "Clima favorável para atividades no campo.";
        }

        ConsultaClima novaAvaliacao = new ConsultaClima(cidade, clima, avaliacao);
        consultaClimaService.createConsulta(novaAvaliacao);

        return new ClimaAvaliacaoResponse(cidade, clima, avaliacao);
    }
}