package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import com.AgriPecu.AgriPecu.domain.FaixaTemperatura;
import org.springframework.stereotype.Component;

@Component
public class RegraProducaoLeite implements RegraRecomendacao {

    private static final FaixaTemperatura FAIXA_IDEAL = FaixaTemperatura.fechada(18, 25);
    private static final double LIMITE_QUEDA_PRODUCAO = 30;

    @Override
    public Atividade atividade() {
        return Atividade.PRODUCAO_LEITE;
    }

    @Override
    public String recomendar(CondicaoClimatica clima) {
        double temperatura = clima.temperatura();
        if (FAIXA_IDEAL.contem(temperatura)) {
            return "Condições ideais para produção de leite.";
        }
        if (temperatura > LIMITE_QUEDA_PRODUCAO) {
            return "Temperatura alta. Redução na produção de leite esperada.";
        }
        return "Temperatura fora do ideal para alta produtividade leiteira.";
    }
}
