package com.AgriPecu.AgriPecu.client;

import java.util.Locale;

/**
 * Condição climática atual de uma cidade, já extraída da resposta do OpenWeather.
 *
 * @param temperatura temperatura em graus Celsius
 * @param descricao   descrição do tempo em português (ex.: "céu limpo")
 */
public record CondicaoClimatica(double temperatura, String descricao) {

    /** Texto exibido ao usuário, no formato "descrição, 23.5°C". */
    public String resumo() {
        return descricao + ", " + temperatura + "°C";
    }

    /** Indica se a descrição do tempo menciona o termo, sem diferenciar maiúsculas. */
    public boolean descricaoMenciona(String termo) {
        return descricao.toLowerCase(Locale.ROOT).contains(termo);
    }
}
