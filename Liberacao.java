package br.com.ifmt.liberacao.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
public class Liberacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoLiberacao tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaLiberacao categoria;

    @ManyToOne
    private Aluno aluno;

    @ManyToOne(optional = false)
    private Turma turma;

    @ManyToOne(optional = false)
    private Secretaria atendente;

    @ManyToOne
    private Professor professorResponsavel;

    @Column(nullable = false)
    private LocalDate dataEmissao;

    private LocalTime horarioSaida;

    @Column(nullable = false, length = 1000)
    private String motivo;

    @Column(length = 500)
    private String comprovacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusLiberacao status;

    private boolean exigeProfessor;

    private LocalDateTime professorDecisaoEm;

    @ManyToOne
    private Porteiro porteiro;

    private LocalDateTime porteiroDecisaoEm;

    private LocalDateTime criadoEm;

    public Liberacao() {
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipoLiberacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoLiberacao tipo) {
        this.tipo = tipo;
    }

    public CategoriaLiberacao getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaLiberacao categoria) {
        this.categoria = categoria;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public Turma getTurma() {
        return turma;
    }

    public void setTurma(Turma turma) {
        this.turma = turma;
    }

    public Secretaria getAtendente() {
        return atendente;
    }

    public void setAtendente(Secretaria atendente) {
        this.atendente = atendente;
    }

    public Professor getProfessorResponsavel() {
        return professorResponsavel;
    }

    public void setProfessorResponsavel(Professor professorResponsavel) {
        this.professorResponsavel = professorResponsavel;
    }

    public LocalDate getDataEmissao() {
        return dataEmissao;
    }

    public void setDataEmissao(LocalDate dataEmissao) {
        this.dataEmissao = dataEmissao;
    }

    public LocalTime getHorarioSaida() {
        return horarioSaida;
    }

    public void setHorarioSaida(LocalTime horarioSaida) {
        this.horarioSaida = horarioSaida;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getComprovacao() {
        return comprovacao;
    }

    public void setComprovacao(String comprovacao) {
        this.comprovacao = comprovacao;
    }

    public StatusLiberacao getStatus() {
        return status;
    }

    public void setStatus(StatusLiberacao status) {
        this.status = status;
    }

    public boolean isExigeProfessor() {
        return exigeProfessor;
    }

    public void setExigeProfessor(boolean exigeProfessor) {
        this.exigeProfessor = exigeProfessor;
    }

    public LocalDateTime getProfessorDecisaoEm() {
        return professorDecisaoEm;
    }

    public void setProfessorDecisaoEm(LocalDateTime professorDecisaoEm) {
        this.professorDecisaoEm = professorDecisaoEm;
    }

    public Porteiro getPorteiro() {
        return porteiro;
    }

    public void setPorteiro(Porteiro porteiro) {
        this.porteiro = porteiro;
    }

    public LocalDateTime getPorteiroDecisaoEm() {
        return porteiroDecisaoEm;
    }

    public void setPorteiroDecisaoEm(LocalDateTime porteiroDecisaoEm) {
        this.porteiroDecisaoEm = porteiroDecisaoEm;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    // ---------- Métodos de apoio para as telas (não viram colunas) ----------

    public String getNumero() {
        return id == null ? "DL-????" : String.format("DL-%04d", id);
    }

    public boolean isAguardandoProfessor() {
        return exigeProfessor && (status == StatusLiberacao.PENDENTE || status == StatusLiberacao.EM_ANALISE);
    }

    public boolean isAguardandoPorteiro() {
        return status == StatusLiberacao.AUTORIZADA;
    }

    public String getDestinatario() {
        if (aluno != null) {
            return aluno.getNome();
        }
        return "Todos os alunos da turma " + turma.getNome();
    }

    public String getNomeProfessorResponsavel() {
        return professorResponsavel == null ? "Não identificado nos horários" : "Prof. " + professorResponsavel.getNome();
    }

    public String getDisciplinaResponsavel() {
        if (professorResponsavel == null || professorResponsavel.getDisciplina() == null) {
            return "-";
        }
        return professorResponsavel.getDisciplina();
    }

    public String getAutorizacaoProfessorRotulo() {
        if (!exigeProfessor) {
            return "DISPENSADA";
        }
        if (status == StatusLiberacao.PENDENTE || status == StatusLiberacao.EM_ANALISE) {
            return "AGUARDANDO";
        }
        if (status == StatusLiberacao.RECUSADA) {
            return "RECUSADO";
        }
        return "AUTORIZADO";
    }

    public String getAutorizacaoProfessorCss() {
        if (!exigeProfessor) {
            return "autorizado";
        }
        if (status == StatusLiberacao.PENDENTE || status == StatusLiberacao.EM_ANALISE) {
            return "pendente";
        }
        if (status == StatusLiberacao.RECUSADA) {
            return "recusado";
        }
        return "autorizado";
    }

    public String getSaidaRotulo() {
        return switch (status) {
            case AUTORIZADA -> "AGUARDANDO";
            case SAIDA_LIBERADA -> "SAÍDA AUTORIZADA";
            case SAIDA_NEGADA -> "NÃO AUTORIZADA";
            case RECUSADA -> "RECUSADA PELO PROFESSOR";
            default -> "AGUARDANDO PROFESSOR";
        };
    }

    public String getSaidaCss() {
        return switch (status) {
            case SAIDA_LIBERADA -> "autorizado";
            case SAIDA_NEGADA, RECUSADA -> "recusado";
            default -> "pendente";
        };
    }

}
