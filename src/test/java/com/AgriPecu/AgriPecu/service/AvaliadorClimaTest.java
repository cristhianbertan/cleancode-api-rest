package com.AgriPecu.AgriPecu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AvaliadorClimaTest {

    private final AvaliadorClima avaliador = new AvaliadorClima();

    @ParameterizedTest(name = "{0}°C com \"{1}\" é favorável? {2}")
    @CsvSource(delimiter = '|', value = {
        "10.0 | céu limpo   | true",
        "35.0 | céu limpo   | true",
        "9.9  | céu limpo   | false",
        "35.1 | céu limpo   | false",
        "25.0 | chuva leve  | false",
        "25.0 | tempestade  | false",
        "25.0 | Chuva forte | false",
        "25.0 | Tempestade  | false",
    })
    void deveAvaliarTemperaturaEPrecipitacao(double temperatura, String descricao, boolean favoravel) {
        String esperado = favoravel ? AvaliadorClima.FAVORAVEL : AvaliadorClima.DESFAVORAVEL;

        assertEquals(esperado, avaliador.avaliar(new CondicaoClimatica(temperatura, descricao)));
    }
}
