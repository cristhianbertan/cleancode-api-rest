package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import org.springframework.stereotype.Component;

@Component
public class RegraManejo implements RegraRecomendacao {

    private static final double TEMPERATURA_MAXIMA = 28;

    @Override
    public Atividade atividade() {
        return Atividade.MANEJO;
    }

    @Override
    public String recomendar(CondicaoClimatica clima) {
        if (clima.temperatura() <= TEMPERATURA_MAXIMA) {
            return "Temperatura adequada para manejo de animais.";
        }
        return "Alta temperatura. Prover sombra e água para os animais.";
    }
}
