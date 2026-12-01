package br.com.agripecu.dto;

/** Clima atual e a avaliação (favorável ou desfavorável) para o campo. */
public record ClimaAvaliacaoResponse(String cidade, String clima, String avaliacao) {
}
