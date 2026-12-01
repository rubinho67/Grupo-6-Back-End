package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.LiberacaoDTO;
import br.com.ifmt.liberacao.DTO.LiberacaoTurmaDTO;
import br.com.ifmt.liberacao.model.Aluno;
import br.com.ifmt.liberacao.model.CategoriaLiberacao;
import br.com.ifmt.liberacao.model.Horario;
import br.com.ifmt.liberacao.model.Liberacao;
import br.com.ifmt.liberacao.model.Professor;
import br.com.ifmt.liberacao.model.StatusLiberacao;
import br.com.ifmt.liberacao.model.TipoLiberacao;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.LiberacaoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
@Service
public class LiberacaoService {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    private LiberacaoRepository repository;

    @Autowired
    private AlunoService alunoService;

    @Autowired
    private TurmaService turmaService;

    @Autowired
    private SecretariaService secretariaService;

    @Autowired
    private PorteiroService porteiroService;

    @Autowired
    private HorarioService horarioService;

    // ---------- Consultas ----------

    // Lista liberações filtrando por departamento (do curso da turma) e/ou status. Filtros nulos = sem filtro.
    public List<Liberacao> listar(Long departamentoId, Collection<StatusLiberacao> status) {
        List<Liberacao> base = (status == null || status.isEmpty())
                ? repository.findAllByOrderByIdDesc()
                : repository.findByStatusInOrderByIdDesc(status);
        if (departamentoId == null) {
            return base;
        }
        return base.stream()
                .filter(l -> departamentoId.equals(l.getTurma().getCurso().getDepartamento().getId()))
                .collect(Collectors.toList());
    }

    public Liberacao buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Liberação não encontrada."));
    }

    // Texto das aulas que o aluno/turma vai perder, ex.: "10:00-10:50 · Matemática"
    public List<String> aulasAfetadasTexto(Liberacao l) {
        return horarioService.aulasAfetadas(l.getTurma(), l.getDataEmissao(), l.getHorarioSaida()).stream()
                .map(h -> h.getHoraInicio().format(HORA) + "-" + h.getHoraFim().format(HORA) + " · " + h.getDisciplina())
                .collect(Collectors.toList());
    }

    // ---------- Emissão pela secretaria ----------

    public Liberacao emitirIndividual(LiberacaoDTO dto) {
        Validacao.obrigatorio(dto.getAlunoId(), "Aluno");
        Validacao.obrigatorio(dto.getAtendenteId(), "Atendente da secretaria");
        Validacao.obrigatorio(dto.getDataEmissao(), "Data da emissão");
        String motivo = Validacao.texto(dto.getMotivo(), "Motivo da saída");

        StatusLiberacao status = dto.getStatus() == null ? StatusLiberacao.PENDENTE : dto.getStatus();
        if (status != StatusLiberacao.PENDENTE && status != StatusLiberacao.EM_ANALISE) {
            throw new RegraNegocioException("O status inicial deve ser Pendente ou Em análise.");
        }

        Aluno aluno = alunoService.buscarEntidade(dto.getAlunoId());

        Liberacao l = new Liberacao();
        l.setTipo(TipoLiberacao.INDIVIDUAL);
        l.setCategoria(CategoriaLiberacao.JUSTIFICATIVA_ALUNO);
        l.setAluno(aluno);
        l.setTurma(aluno.getTurma());
        l.setAtendente(secretariaService.buscarEntidade(dto.getAtendenteId()));
        l.setDataEmissao(dto.getDataEmissao());
        // O formulário não pede horário: se a liberação é de hoje, usamos a hora atual.
        l.setHorarioSaida(LocalDate.now().equals(dto.getDataEmissao()) ? LocalTime.now().withSecond(0).withNano(0) : null);
        l.setMotivo(motivo);
        l.setStatus(status);
        l.setExigeProfessor(true);
        l.setProfessorResponsavel(descobrirProfessor(l));
        l.setCriadoEm(LocalDateTime.now());
        return repository.save(l);
    }

    public Liberacao emitirTurma(LiberacaoTurmaDTO dto) {
        Validacao.obrigatorio(dto.getTurmaId(), "Turma");
        Validacao.obrigatorio(dto.getAtendenteId(), "Atendente da secretaria");
        Validacao.obrigatorio(dto.getDataEmissao(), "Data da emissão");
        Validacao.obrigatorio(dto.getHorarioSaida(), "Horário de saída");
        Validacao.obrigatorio(dto.getCategoria(), "Categoria");
        String motivo = Validacao.texto(dto.getMotivo(), "Motivo da saída");
        String comprovacao = Validacao.texto(dto.getComprovacao(), "Comprovação");

        Turma turma = turmaService.buscarEntidade(dto.getTurmaId());

        Liberacao l = new Liberacao();
        l.setTipo(TipoLiberacao.TURMA);
        l.setCategoria(dto.getCategoria());
        l.setTurma(turma);
        l.setAtendente(secretariaService.buscarEntidade(dto.getAtendenteId()));
        l.setDataEmissao(dto.getDataEmissao());
        l.setHorarioSaida(dto.getHorarioSaida());
        l.setMotivo(motivo);
        l.setComprovacao(comprovacao);
        l.setCriadoEm(LocalDateTime.now());
        l.setProfessorResponsavel(descobrirProfessor(l));

        // REGRA: se o professor faltou, não faz sentido pedir a autorização dele.
        // A liberação já nasce autorizada pela secretaria e vai direto para a portaria.
        if (dto.getCategoria() == CategoriaLiberacao.AUSENCIA_PROFESSOR) {
            l.setExigeProfessor(false);
            l.setStatus(StatusLiberacao.AUTORIZADA);
        } else {
            l.setExigeProfessor(true);
            l.setStatus(StatusLiberacao.PENDENTE);
        }
        return repository.save(l);
    }

    // Usa a grade de horários para achar o professor que está (ou estará) em aula com a turma.
    private Professor descobrirProfessor(Liberacao l) {
        return horarioService.aulaEm(l.getTurma(), l.getDataEmissao(), l.getHorarioSaida())
                .map(Horario::getProfessor)
                .orElse(null);
    }

    // ---------- Decisão do professor ----------

    public void professorAutorizar(Long id) {
        Liberacao l = buscarPorId(id);
        if (!l.isAguardandoProfessor()) {
            throw new RegraNegocioException("Esta liberação não está aguardando a autorização do professor.");
        }
        l.setStatus(StatusLiberacao.AUTORIZADA);
        l.setProfessorDecisaoEm(LocalDateTime.now());
        repository.save(l);
    }

    public void professorRecusar(Long id) {
        Liberacao l = buscarPorId(id);
        if (!l.isAguardandoProfessor()) {
            throw new RegraNegocioException("Esta liberação não está aguardando a autorização do professor.");
        }
        l.setStatus(StatusLiberacao.RECUSADA);
        l.setProfessorDecisaoEm(LocalDateTime.now());
        repository.save(l);
    }

    // ---------- Decisão do porteiro ----------

    public void porteiroLiberar(Long id, Long porteiroId, boolean confirmouDocumento, boolean confirmouProfessor) {
        Liberacao l = buscarPorId(id);
        if (!l.isAguardandoPorteiro()) {
            throw new RegraNegocioException("Esta liberação não está aguardando a conferência da portaria.");
        }
        Validacao.obrigatorio(porteiroId, "Porteiro responsável");
        if (!confirmouDocumento || !confirmouProfessor) {
            throw new RegraNegocioException("Confirme as duas informações antes de autorizar a saída.");
        }
        l.setPorteiro(porteiroService.buscarEntidade(porteiroId));
        l.setStatus(StatusLiberacao.SAIDA_LIBERADA);
        l.setPorteiroDecisaoEm(LocalDateTime.now());
        repository.save(l);
    }

    public void porteiroNegar(Long id, Long porteiroId) {
        Liberacao l = buscarPorId(id);
        if (!l.isAguardandoPorteiro()) {
            throw new RegraNegocioException("Esta liberação não está aguardando a conferência da portaria.");
        }
        if (porteiroId != null) {
            l.setPorteiro(porteiroService.buscarEntidade(porteiroId));
        }
        l.setStatus(StatusLiberacao.SAIDA_NEGADA);
        l.setPorteiroDecisaoEm(LocalDateTime.now());
        repository.save(l);
    }

}
