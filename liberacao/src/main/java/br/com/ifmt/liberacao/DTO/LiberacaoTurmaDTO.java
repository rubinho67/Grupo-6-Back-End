package br.com.ifmt.liberacao.DTO;

import br.com.ifmt.liberacao.model.CategoriaLiberacao;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;

public class LiberacaoTurmaDTO {

    private Long turmaId;

    private Long atendenteId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataEmissao = LocalDate.now();

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime horarioSaida;

    private CategoriaLiberacao categoria;

    private String motivo;

    private String comprovacao;

    public LiberacaoTurmaDTO() {
    }

    // Getters e Setters
    public Long getTurmaId() {
        return turmaId;
    }

    public void setTurmaId(Long turmaId) {
        this.turmaId = turmaId;
    }

    public Long getAtendenteId() {
        return atendenteId;
    }

    public void setAtendenteId(Long atendenteId) {
        this.atendenteId = atendenteId;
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

    public CategoriaLiberacao getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaLiberacao categoria) {
        this.categoria = categoria;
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

}
