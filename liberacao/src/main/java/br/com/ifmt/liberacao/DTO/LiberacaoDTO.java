package br.com.ifmt.liberacao.DTO;

import br.com.ifmt.liberacao.model.StatusLiberacao;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class LiberacaoDTO {

    private Long alunoId;

    private Long atendenteId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataEmissao = LocalDate.now();

    private StatusLiberacao status = StatusLiberacao.PENDENTE;

    private String motivo;

    public LiberacaoDTO() {
    }

    // Getters e Setters
    public Long getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(Long alunoId) {
        this.alunoId = alunoId;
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

    public StatusLiberacao getStatus() {
        return status;
    }

    public void setStatus(StatusLiberacao status) {
        this.status = status;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

}
