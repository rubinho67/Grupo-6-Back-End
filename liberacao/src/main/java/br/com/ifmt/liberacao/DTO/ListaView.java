package br.com.ifmt.liberacao.DTO;

import br.com.ifmt.liberacao.model.Departamento;
import br.com.ifmt.liberacao.model.StatusLiberacao;
import br.com.ifmt.liberacao.model.Turma;
import java.util.ArrayList;
import java.util.List;

// Descreve uma tela de listagem genérica (templates/lista.html).
// Os controllers montam este objeto e o Thymeleaf desenha a tabela.
public class ListaView {

    private String titulo;
    private String subtitulo;
    private String baseUrl;
    private String novoRotulo;
    private String novoUrl;
    private List<String> colunas = new ArrayList<>();
    private List<Linha> linhas = new ArrayList<>();
    private boolean comStatus;

    // filtros opcionais
    private boolean comFiltroDepartamento;
    private boolean comFiltroStatus;
    private boolean comFiltroTurma;
    private List<Departamento> departamentos = new ArrayList<>();
    private List<StatusLiberacao> statuses = new ArrayList<>();
    private List<Turma> turmas = new ArrayList<>();
    private Long departamentoId;
    private String statusSelecionado;
    private Long turmaId;

    public ListaView(String titulo, String subtitulo, String baseUrl) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.baseUrl = baseUrl;
    }

    // "-" para valores vazios
    public static String valor(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    // Linha padrão de CRUD: com os botões Editar e Excluir.
    public void addLinha(Long id, String... valores) {
        Linha linha = new Linha(List.of(valores));
        linha.getAcoes().add(Acao.link("Editar", baseUrl + "/editar/" + id));
        linha.getAcoes().add(Acao.post("Excluir", baseUrl + "/excluir/" + id, "Tem certeza que deseja excluir este registro?"));
        linhas.add(linha);
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getSubtitulo() { return subtitulo; }
    public void setSubtitulo(String subtitulo) { this.subtitulo = subtitulo; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getNovoRotulo() { return novoRotulo; }
    public void setNovoRotulo(String novoRotulo) { this.novoRotulo = novoRotulo; }
    public String getNovoUrl() { return novoUrl; }
    public void setNovoUrl(String novoUrl) { this.novoUrl = novoUrl; }
    public List<String> getColunas() { return colunas; }
    public void setColunas(List<String> colunas) { this.colunas = colunas; }
    public List<Linha> getLinhas() { return linhas; }
    public void setLinhas(List<Linha> linhas) { this.linhas = linhas; }
    public boolean isComStatus() { return comStatus; }
    public void setComStatus(boolean comStatus) { this.comStatus = comStatus; }
    public boolean isComFiltroDepartamento() { return comFiltroDepartamento; }
    public void setComFiltroDepartamento(boolean v) { this.comFiltroDepartamento = v; }
    public boolean isComFiltroStatus() { return comFiltroStatus; }
    public void setComFiltroStatus(boolean v) { this.comFiltroStatus = v; }
    public boolean isComFiltroTurma() { return comFiltroTurma; }
    public void setComFiltroTurma(boolean v) { this.comFiltroTurma = v; }
    public List<Departamento> getDepartamentos() { return departamentos; }
    public void setDepartamentos(List<Departamento> departamentos) { this.departamentos = departamentos; }
    public List<StatusLiberacao> getStatuses() { return statuses; }
    public void setStatuses(List<StatusLiberacao> statuses) { this.statuses = statuses; }
    public List<Turma> getTurmas() { return turmas; }
    public void setTurmas(List<Turma> turmas) { this.turmas = turmas; }
    public Long getDepartamentoId() { return departamentoId; }
    public void setDepartamentoId(Long departamentoId) { this.departamentoId = departamentoId; }
    public String getStatusSelecionado() { return statusSelecionado; }
    public void setStatusSelecionado(String statusSelecionado) { this.statusSelecionado = statusSelecionado; }
    public Long getTurmaId() { return turmaId; }
    public void setTurmaId(Long turmaId) { this.turmaId = turmaId; }

    // ---------------- Linha da tabela ----------------
    public static class Linha {

        private List<String> valores;
        private List<Acao> acoes = new ArrayList<>();
        private String statusRotulo;
        private String statusCss;

        public Linha(List<String> valores) {
            this.valores = valores;
        }

        public List<String> getValores() { return valores; }
        public void setValores(List<String> valores) { this.valores = valores; }
        public List<Acao> getAcoes() { return acoes; }
        public void setAcoes(List<Acao> acoes) { this.acoes = acoes; }
        public String getStatusRotulo() { return statusRotulo; }
        public void setStatusRotulo(String statusRotulo) { this.statusRotulo = statusRotulo; }
        public String getStatusCss() { return statusCss; }
        public void setStatusCss(String statusCss) { this.statusCss = statusCss; }
    }

    // ---------------- Botão/link de uma linha ----------------
    public static class Acao {

        private String rotulo;
        private String url;
        private boolean post;
        private String confirmacao;

        public static Acao link(String rotulo, String url) {
            Acao a = new Acao();
            a.rotulo = rotulo;
            a.url = url;
            a.post = false;
            return a;
        }

        public static Acao post(String rotulo, String url, String confirmacao) {
            Acao a = new Acao();
            a.rotulo = rotulo;
            a.url = url;
            a.post = true;
            a.confirmacao = confirmacao;
            return a;
        }

        public String getRotulo() { return rotulo; }
        public String getUrl() { return url; }
        public boolean isPost() { return post; }
        public String getConfirmacao() { return confirmacao; }
    }

}
