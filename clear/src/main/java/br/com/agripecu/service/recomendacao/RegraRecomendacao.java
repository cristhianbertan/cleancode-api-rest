package br.com.agripecu.service.recomendacao;

import br.com.agripecu.client.CondicaoClimatica;
import br.com.agripecu.domain.Atividade;

/** Estratégia de recomendação para uma atividade rural (padrão Strategy). */
public interface RegraRecomendacao {

    /** Atividade atendida por esta regra. */
    Atividade atividade();

    /** Texto de recomendação para a condição climática atual. */
    String recomendar(CondicaoClimatica clima);
}
