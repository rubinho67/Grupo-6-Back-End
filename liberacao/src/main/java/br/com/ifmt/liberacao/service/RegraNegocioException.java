package br.com.ifmt.liberacao.service;

// Lançada pelos Services quando uma regra de negócio é violada.
// O Controller captura e mostra a mensagem na tela.
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }

}
