package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import com.AgriPecu.AgriPecu.domain.FaixaTemperatura;
import org.springframework.stereotype.Component;

@Component
public class RegraAragem implements RegraRecomendacao {

    private static final FaixaTemperatura FAIXA_IDEAL = FaixaTemperatura.fechada(20, 30);

    @Override
    public Atividade atividade() {
        return Atividade.ARAGEM;
    }

    @Override
    public String recomendar(CondicaoClimatica clima) {
        if (FAIXA_IDEAL.contem(clima.temperatura())) {
            return "Temperatura adequada para preparo do solo. Verifique umidade do solo.";
        }
        return "Temperatura fora do ideal para aragem. Aguardar melhores condições.";
    }
}
