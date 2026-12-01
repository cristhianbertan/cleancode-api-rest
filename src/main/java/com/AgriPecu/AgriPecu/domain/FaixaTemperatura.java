package com.AgriPecu.AgriPecu.domain;

/**
 * Faixa de temperatura em graus Celsius. O limite mínimo é sempre inclusivo;
 * o máximo pode ser inclusivo ({@link #fechada}) ou exclusivo ({@link #semiAberta}).
 */
public record FaixaTemperatura(double minima, double maxima, boolean incluiMaxima) {

    /** Faixa [minima, maxima]. */
    public static FaixaTemperatura fechada(double minima, double maxima) {
        return new FaixaTemperatura(minima, maxima, true);
    }

    /** Faixa [minima, maxima). */
    public static FaixaTemperatura semiAberta(double minima, double maxima) {
        return new FaixaTemperatura(minima, maxima, false);
    }

    public boolean contem(double temperatura) {
        boolean abaixoDoMaximo = incluiMaxima ? temperatura <= maxima : temperatura < maxima;
        return temperatura >= minima && abaixoDoMaximo;
    }
}
