package com.AgriPecu.AgriPecu.service.recomendacao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecomendacaoServiceTest {

    private static final CondicaoClimatica CLIMA = new CondicaoClimatica(25.0, "céu limpo");

    private static RegraRecomendacao regraFixa(Atividade atividade, String texto) {
        return new RegraRecomendacao() {
            @Override
            public Atividade atividade() {
                return atividade;
            }

            @Override
            public String recomendar(CondicaoClimatica clima) {
                return texto;
            }
        };
    }

    @Test
    void deveDelegarParaARegraDaAtividade() {
        RecomendacaoService service = new RecomendacaoService(List.of(
                regraFixa(Atividade.COLHEITA, "regra de colheita"),
                regraFixa(Atividade.PLANTIO, "regra de plantio")));

        assertEquals("regra de plantio", service.recomendar("agricultura", "plantio", CLIMA));
    }

    @Test
    void deveInformarAtividadeNaoReconhecidaDoTipo() {
        RecomendacaoService service = new RecomendacaoService(List.of());

        assertEquals("Atividade agrícola não reconhecida.",
                service.recomendar("agricultura", "irrigacao", CLIMA));
        assertEquals("Atividade pecuária não reconhecida.",
                service.recomendar("pecuaria", "colheita", CLIMA));
    }

    @Test
    void deveResponderSemRecomendacaoParaTipoDesconhecido() {
        RecomendacaoService service = new RecomendacaoService(List.of(regraFixa(Atividade.COLHEITA, "x")));

        assertEquals("Sem recomendação específica para essa atividade.",
                service.recomendar("piscicultura", "colheita", CLIMA));
    }
}
