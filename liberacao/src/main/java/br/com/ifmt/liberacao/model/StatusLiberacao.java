package br.com.ifmt.liberacao.model;

public enum StatusLiberacao {

    PENDENTE("Pendente", "pendente"),
    EM_ANALISE("Em análise", "pendente"),
    AUTORIZADA("Autorizada", "autorizado"),
    RECUSADA("Recusada", "recusado"),
    SAIDA_LIBERADA("Saída liberada", "autorizado"),
    SAIDA_NEGADA("Saída negada", "recusado");

    private final String rotulo;
    // nome da classe CSS do style.css (.status.pendente / .autorizado / .recusado)
    private final String css;

    StatusLiberacao(String rotulo, String css) {
        this.rotulo = rotulo;
        this.css = css;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String getCss() {
        return css;
    }

}
