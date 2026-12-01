package com.AgriPecu.AgriPecu.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AtividadeTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "AGRICULTURA | colheita          | COLHEITA",
        "AGRICULTURA | Plantio           | PLANTIO",
        "AGRICULTURA | preparo do solo   | ARAGEM",
        "AGRICULTURA | pulverizacao      | PULVERIZACAO",
        "PECUARIA    | pasto             | PASTOREIO",
        "PECUARIA    | confinamento      | MANEJO",
        "PECUARIA    | parto             | REPRODUCAO",
        "PECUARIA    | producao de leite | PRODUCAO_LEITE",
    })
    void deveReconhecerNomesESinonimos(TipoProducao tipo, String texto, Atividade esperada) {
        assertEquals(Optional.of(esperada), Atividade.de(tipo, texto));
    }

    @Test
    void naoDeveAceitarAtividadeDeOutroTipo() {
        assertEquals(Optional.empty(), Atividade.de(TipoProducao.PECUARIA, "colheita"));
    }

    @Test
    void deveRetornarVazioParaAtividadeDesconhecidaOuAusente() {
        assertEquals(Optional.empty(), Atividade.de(TipoProducao.AGRICULTURA, "irrigacao"));
        assertEquals(Optional.empty(), Atividade.de(TipoProducao.AGRICULTURA, null));
    }
}
