package com.AgriPecu.AgriPecu.dto;

/** Condições atuais da cidade e a recomendação para a atividade. */
public record ClimaResponse(String cidade, String condicoesAtuais, String recomendacao) {
}
