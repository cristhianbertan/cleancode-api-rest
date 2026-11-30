package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import com.AgriPecu.AgriPecu.domain.FaixaTemperatura;
import org.springframework.stereotype.Component;

@Component
public class RegraReproducao implements RegraRecomendacao {

    private static final FaixaTemperatura FAIXA_IDEAL = FaixaTemperatura.fechada(20, 28);

    @Override
    public Atividade atividade() {
        return Atividade.REPRODUCAO;
    }

    @Override
    public String recomendar(CondicaoClimatica clima) {
        if (FAIXA_IDEAL.contem(clima.temperatura())) {
            return "Temperatura ideal para reprodução e parto.";
        }
        return "Temperatura inadequada para reprodução. Pode afetar fertilidade.";
    }
}
