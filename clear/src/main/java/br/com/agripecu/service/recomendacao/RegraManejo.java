package br.com.agripecu.service.recomendacao;

import br.com.agripecu.client.CondicaoClimatica;
import br.com.agripecu.domain.Atividade;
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
