package br.com.ifmt.liberacao.model;

public enum TipoLiberacao {

    INDIVIDUAL("Aluno individual"),
    TURMA("Turma inteira");

    private final String rotulo;

    TipoLiberacao(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

}
