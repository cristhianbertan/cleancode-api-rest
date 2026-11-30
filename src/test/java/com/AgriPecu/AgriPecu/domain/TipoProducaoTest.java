package com.AgriPecu.AgriPecu.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class TipoProducaoTest {

    @Test
    void deveReconhecerTiposSemDiferenciarMaiusculas() {
        assertEquals(Optional.of(TipoProducao.AGRICULTURA), TipoProducao.de("Agricultura"));
        assertEquals(Optional.of(TipoProducao.PECUARIA), TipoProducao.de("PECUARIA"));
    }

    @Test
    void deveRetornarVazioParaTipoDesconhecidoOuAusente() {
        assertEquals(Optional.empty(), TipoProducao.de("piscicultura"));
        assertEquals(Optional.empty(), TipoProducao.de(null));
    }
}
