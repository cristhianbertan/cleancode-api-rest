package com.AgriPecu.AgriPecu.exception;

/** Lançada quando o recurso pedido (usuário, consulta) não existe. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
