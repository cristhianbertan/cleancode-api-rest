package br.com.agripecu.exception;

/** Lançada quando o recurso pedido (usuário, consulta) não existe. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
