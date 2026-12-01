package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import org.springframework.stereotype.Component;

@Component
public class RegraPulverizacao implements RegraRecomendacao {

    private static final double TEMPERATURA_MAXIMA = 30;

    @Override
    public Atividade atividade() {
        return Atividade.PULVERIZACAO;
    }

    @Override
    public String recomendar(CondicaoClimatica clima) {
        if (clima.temperatura() < TEMPERATURA_MAXIMA) {
            return "Boa temperatura para pulverização. Evite dias com vento forte.";
        }
        return "Evitar pulverização. Temperatura alta pode causar evaporação e deriva.";
    }
}
