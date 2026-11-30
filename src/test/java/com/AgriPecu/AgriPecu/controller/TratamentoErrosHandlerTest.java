package com.AgriPecu.AgriPecu.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.AgriPecu.AgriPecu.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class TratamentoErrosHandlerTest {

    @Test
    void deveResponder404ComAMensagemDaExcecao() {
        ResponseEntity<String> resposta = new TratamentoErrosHandler()
                .recursoNaoEncontrado(new RecursoNaoEncontradoException("Usuário não encontrado."));

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
        assertEquals("Usuário não encontrado.", resposta.getBody());
    }
}
