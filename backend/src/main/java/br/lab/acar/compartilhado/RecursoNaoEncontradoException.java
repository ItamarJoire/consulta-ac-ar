package br.lab.acar.compartilhado;

/** Recurso inexistente. Vira HTTP 404 no tratador de erros. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
