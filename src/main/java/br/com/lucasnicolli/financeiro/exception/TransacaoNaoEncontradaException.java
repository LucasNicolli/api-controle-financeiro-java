package br.com.lucasnicolli.financeiro.exception;

public class TransacaoNaoEncontradaException extends RuntimeException {

    public TransacaoNaoEncontradaException(Long id) {
        super("Transação não encontrada: id " + id);
    }
}
