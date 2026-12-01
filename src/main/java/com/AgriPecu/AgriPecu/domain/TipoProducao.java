package com.AgriPecu.AgriPecu.domain;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Tipo de produção rural para o qual se pede uma recomendação. */
public enum TipoProducao {
    AGRICULTURA("agricultura"),
    PECUARIA("pecuaria");

    private final String nome;

    TipoProducao(String nome) {
        this.nome = nome;
    }

    /** Converte o texto recebido na API, sem diferenciar maiúsculas e minúsculas. */
    public static Optional<TipoProducao> de(String texto) {
        if (texto == null) {
            return Optional.empty();
        }
        String normalizado = texto.toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(tipo -> tipo.nome.equals(normalizado))
                .findFirst();
    }
}
