package br.lab.acar.compartilhado;

/** Violação de uma regra de negócio. Vira HTTP 422 no tratador de erros. */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
