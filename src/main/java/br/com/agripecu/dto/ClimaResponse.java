package br.com.agripecu.dto;

/** Condições atuais da cidade e a recomendação para a atividade. */
public record ClimaResponse(String cidade, String condicoesAtuais, String recomendacao) {
}
