package br.com.ifmt.liberacao.service;

// Pequenos utilitários de validação usados pelos Services.
public final class Validacao {

    private Validacao() {
    }

    // Texto obrigatório: remove espaços das pontas e rejeita vazio.
    public static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException("O campo \"" + campo + "\" é obrigatório.");
        }
        return valor.trim();
    }

    // Texto opcional: vazio vira null.
    public static String opcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    // Qualquer objeto obrigatório (id de select, data, hora...).
    public static void obrigatorio(Object valor, String campo) {
        if (valor == null) {
            throw new RegraNegocioException("O campo \"" + campo + "\" é obrigatório.");
        }
    }

}
