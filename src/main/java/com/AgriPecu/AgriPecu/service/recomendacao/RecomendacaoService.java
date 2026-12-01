package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import com.AgriPecu.AgriPecu.domain.TipoProducao;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Escolhe a regra de recomendação da atividade pedida. */
@Service
public class RecomendacaoService {

    private final Map<Atividade, RegraRecomendacao> regras = new EnumMap<>(Atividade.class);

    public RecomendacaoService(List<RegraRecomendacao> regras) {
        regras.forEach(regra -> this.regras.put(regra.atividade(), regra));
    }

    public String recomendar(TipoProducao tipo, String atividade, CondicaoClimatica clima) {
        return Atividade.de(tipo, atividade)
                .flatMap(this::regraDa)
                .map(regra -> regra.recomendar(clima))
                .orElse(tipo.mensagemAtividadeNaoReconhecida());
    }

    private Optional<RegraRecomendacao> regraDa(Atividade atividade) {
        return Optional.ofNullable(regras.get(atividade));
    }
}
