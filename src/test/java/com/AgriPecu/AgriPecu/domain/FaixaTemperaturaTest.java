package com.AgriPecu.AgriPecu.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FaixaTemperaturaTest {

    @Test
    void faixaFechadaIncluiOsDoisLimites() {
        FaixaTemperatura faixa = FaixaTemperatura.fechada(20, 30);

        assertTrue(faixa.contem(20));
        assertTrue(faixa.contem(25));
        assertTrue(faixa.contem(30));
        assertFalse(faixa.contem(19.9));
        assertFalse(faixa.contem(30.1));
    }

    @Test
    void faixaSemiAbertaExcluiOLimiteMaximo() {
        FaixaTemperatura faixa = FaixaTemperatura.semiAberta(15, 18);

        assertTrue(faixa.contem(15));
        assertTrue(faixa.contem(17.9));
        assertFalse(faixa.contem(18));
        assertFalse(faixa.contem(14.9));
    }
}
