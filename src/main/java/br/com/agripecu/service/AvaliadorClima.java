package br.com.agripecu.service;

import br.com.agripecu.client.CondicaoClimatica;
import br.com.agripecu.domain.FaixaTemperatura;
import org.springframework.stereotype.Component;

/** Diz se o clima atual é favorável para trabalhar no campo. */
@Component
public class AvaliadorClima {

    static final String FAVORAVEL = "Clima favorável para atividades no campo.";
    static final String DESFAVORAVEL = "Clima desfavorável. Risco de interrupções no campo.";

    private static final FaixaTemperatura FAIXA_FAVORAVEL = FaixaTemperatura.fechada(10, 35);

    public String avaliar(CondicaoClimatica clima) {
        if (temPrecipitacao(clima) || !FAIXA_FAVORAVEL.contem(clima.temperatura())) {
            return DESFAVORAVEL;
        }
        return FAVORAVEL;
    }

    private boolean temPrecipitacao(CondicaoClimatica clima) {
        return clima.descricaoMenciona("chuva") || clima.descricaoMenciona("tempestade");
    }
}
