package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import com.AgriPecu.AgriPecu.domain.FaixaTemperatura;
import org.springframework.stereotype.Component;

@Component
public class RegraColheita implements RegraRecomendacao {

    private static final FaixaTemperatura FAIXA_IDEAL = FaixaTemperatura.fechada(20, 30);

    @Override
    public Atividade atividade() {
        return Atividade.COLHEITA;
    }

    @Override
    public String recomendar(CondicaoClimatica clima) {
        if (clima.descricaoMenciona("chuva")) {
            return "Adiar colheita. Previsão de chuva pode prejudicar a qualidade.";
        }
        if (FAIXA_IDEAL.contem(clima.temperatura())) {
            return "Clima ideal para colheita. Aproveite o tempo seco.";
        }
        return "Temperatura fora do ideal para colheita. Avaliar riscos.";
    }
}
