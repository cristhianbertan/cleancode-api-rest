package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;

/** Estratégia de recomendação para uma atividade rural (padrão Strategy). */
public interface RegraRecomendacao {

    /** Atividade atendida por esta regra. */
    Atividade atividade();

    /** Texto de recomendação para a condição climática atual. */
    String recomendar(CondicaoClimatica clima);
}
