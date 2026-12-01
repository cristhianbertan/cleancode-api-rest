package com.AgriPecu.AgriPecu.domain;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Tipo de produção rural para o qual se pede uma recomendação. */
public enum TipoProducao {
    AGRICULTURA("agricultura", "Atividade agrícola não reconhecida."),
    PECUARIA("pecuaria", "Atividade pecuária não reconhecida.");

    private final String nome;
    private final String mensagemAtividadeNaoReconhecida;

    TipoProducao(String nome, String mensagemAtividadeNaoReconhecida) {
        this.nome = nome;
        this.mensagemAtividadeNaoReconhecida = mensagemAtividadeNaoReconhecida;
    }

    public String mensagemAtividadeNaoReconhecida() {
        return mensagemAtividadeNaoReconhecida;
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
