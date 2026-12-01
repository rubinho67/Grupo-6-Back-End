package br.com.ifmt.liberacao.model;

public enum CategoriaLiberacao {

    AUSENCIA_PROFESSOR("Ausência do professor"),
    IMPREVISTO_INSTITUCIONAL("Imprevisto na instituição"),
    JUSTIFICATIVA_ALUNO("Justificativa do aluno"),
    OUTRO("Outro");

    private final String rotulo;

    CategoriaLiberacao(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

}
