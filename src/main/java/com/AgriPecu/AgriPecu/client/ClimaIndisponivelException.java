package com.AgriPecu.AgriPecu.client;

/** Indica que não foi possível obter o clima atual no OpenWeather. */
public class ClimaIndisponivelException extends RuntimeException {

    public ClimaIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public ClimaIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
