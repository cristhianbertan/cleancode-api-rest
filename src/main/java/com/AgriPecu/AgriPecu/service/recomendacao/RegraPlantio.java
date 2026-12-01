package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import com.AgriPecu.AgriPecu.domain.FaixaTemperatura;
import org.springframework.stereotype.Component;

@Component
public class RegraPlantio implements RegraRecomendacao {

    private static final double TEMPERATURA_MINIMA = 10;
    private static final FaixaTemperatura FAIXA_IDEAL = FaixaTemperatura.fechada(18, 30);
    private static final FaixaTemperatura FAIXA_ACEITAVEL = FaixaTemperatura.semiAberta(15, 18);
    private static final double TEMPERATURA_MAXIMA = 35;

    @Override
    public Atividade atividade() {
        return Atividade.PLANTIO;
    }

    @Override
    public String recomendar(CondicaoClimatica clima) {
        double temperatura = clima.temperatura();
        if (temperatura < TEMPERATURA_MINIMA) {
            return "Muito frio para plantio. Risco alto de prejudicar germinação.";
        }
        if (FAIXA_IDEAL.contem(temperatura)) {
            return "Condições ideais para plantio. Culturas recomendadas: Milho, Feijão, Soja.";
        }
        if (FAIXA_ACEITAVEL.contem(temperatura)) {
            return "Temperatura aceitável para plantio. Recomendado: Trigo.";
        }
        if (temperatura > TEMPERATURA_MAXIMA) {
            return "Temperatura muito alta. Risco de queimar mudas.";
        }
        return "Temperatura fora do ideal. Avaliar cultura específica.";
    }
}
