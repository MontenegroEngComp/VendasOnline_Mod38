package br.com.rpires.exceptions;

// Uma regra não foi cumprida. A mensagem é mostrada na tela.
public class NegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public NegocioException(String mensagem) {
        super(mensagem);
    }
}
