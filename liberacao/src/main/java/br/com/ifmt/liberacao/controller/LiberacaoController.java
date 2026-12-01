package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.LiberacaoDTO;
import br.com.ifmt.liberacao.DTO.LiberacaoTurmaDTO;
import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.model.CategoriaLiberacao;
import br.com.ifmt.liberacao.model.Liberacao;
import br.com.ifmt.liberacao.model.StatusLiberacao;
import br.com.ifmt.liberacao.service.AlunoService;
import br.com.ifmt.liberacao.service.DepartamentoService;
import br.com.ifmt.liberacao.service.LiberacaoService;
import br.com.ifmt.liberacao.service.PorteiroService;
import br.com.ifmt.liberacao.service.RegraNegocioException;
import br.com.ifmt.liberacao.service.SecretariaService;
import br.com.ifmt.liberacao.service.TurmaService;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class LiberacaoController {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private LiberacaoService service;

    @Autowired
    private AlunoService alunoService;

    @Autowired
    private TurmaService turmaService;

    @Autowired
    private SecretariaService secretariaService;

    @Autowired
    private PorteiroService porteiroService;

    @Autowired
    private DepartamentoService departamentoService;

    // =====================================================================
    // LISTAS
    // =====================================================================

    // Histórico: todas as liberações, com filtro por departamento e status
    @GetMapping("/liberacoes")
    public String historico(@RequestParam(required = false) Long departamentoId,
                            @RequestParam(required = false) String status,
                            Model model) {
        StatusLiberacao filtro = (status == null || status.isBlank()) ? null : StatusLiberacao.valueOf(status);

        ListaView lista = novaLista("Histórico de Liberações", "Todas as liberações emitidas pela secretaria", "/liberacoes");
        lista.setComFiltroDepartamento(true);
        lista.setComFiltroStatus(true);
        lista.setStatuses(List.of(StatusLiberacao.values()));
        lista.setStatusSelecionado(status);
        lista.setDepartamentoId(departamentoId);
        lista.setDepartamentos(departamentoService.listar());
        lista.setNovoRotulo("+ Emitir liberação de aluno");
        lista.setNovoUrl("/liberacoes/nova");

        List<Liberacao> liberacoes = service.listar(departamentoId, filtro == null ? null : List.of(filtro));
        preencher(lista, liberacoes, "Ver documento");
        model.addAttribute("lista", lista);
        return "lista";
    }

    // Fila do professor: liberações aguardando a autorização dele
    @GetMapping("/professor/autorizacoes")
    public String filaProfessor(@RequestParam(required = false) Long departamentoId, Model model) {
        ListaView lista = novaLista("Autorização do Professor", "Liberações aguardando a decisão do professor", "/professor/autorizacoes");
        lista.setComFiltroDepartamento(true);
        lista.setDepartamentoId(departamentoId);
        lista.setDepartamentos(departamentoService.listar());

        List<Liberacao> liberacoes = service.listar(departamentoId, List.of(StatusLiberacao.PENDENTE, StatusLiberacao.EM_ANALISE));
        preencher(lista, liberacoes, "Analisar");
        model.addAttribute("lista", lista);
        return "lista";
    }

    // Fila do porteiro: liberações já autorizadas, aguardando a conferência na portaria
    @GetMapping("/porteiro/saidas")
    public String filaPorteiro(@RequestParam(required = false) Long departamentoId, Model model) {
        ListaView lista = novaLista("Autorização do Porteiro", "Liberações autorizadas aguardando a conferência na portaria", "/porteiro/saidas");
        lista.setComFiltroDepartamento(true);
        lista.setDepartamentoId(departamentoId);
        lista.setDepartamentos(departamentoService.listar());

        List<Liberacao> liberacoes = service.listar(departamentoId, List.of(StatusLiberacao.AUTORIZADA));
        preencher(lista, liberacoes, "Conferir");
        model.addAttribute("lista", lista);
        return "lista";
    }

    private ListaView novaLista(String titulo, String subtitulo, String baseUrl) {
        ListaView lista = new ListaView(titulo, subtitulo, baseUrl);
        lista.setColunas(List.of("Nº", "Aluno / Turma", "Turma", "Data", "Motivo"));
        lista.setComStatus(true);
        return lista;
    }

    private void preencher(ListaView lista, List<Liberacao> liberacoes, String rotuloAcao) {
        for (Liberacao l : liberacoes) {
            ListaView.Linha linha = new ListaView.Linha(List.of(
                    l.getNumero(), l.getDestinatario(), l.getTurma().getNome(),
                    l.getDataEmissao().format(DATA), l.getMotivo()));
            linha.setStatusRotulo(l.getStatus().getRotulo());
            linha.setStatusCss(l.getStatus().getCss());
            // Aguardando professor (ou recusada) abre a tela do professor; as demais, a da portaria.
            boolean telaProfessor = l.isAguardandoProfessor() || l.getStatus() == StatusLiberacao.RECUSADA;
            String url = "/liberacoes/" + l.getId() + (telaProfessor ? "/professor" : "/porteiro");
            linha.getAcoes().add(ListaView.Acao.link(rotuloAcao, url));
            lista.getLinhas().add(linha);
        }
    }

    // =====================================================================
    // EMISSÃO (secretaria)
    // =====================================================================

    @GetMapping("/liberacoes/nova")
    public String nova(Model model) {
        model.addAttribute("form", new LiberacaoDTO());
        carregarOpcoes(model);
        return "emissao-liberacao";
    }

    @PostMapping("/liberacoes/salvar")
    public String salvar(@ModelAttribute("form") LiberacaoDTO form, Model model, RedirectAttributes redirect) {
        try {
            Liberacao l = service.emitirIndividual(form);
            redirect.addFlashAttribute("mensagem", "Liberação " + l.getNumero() + " emitida com sucesso!");
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "emissao-liberacao";
        }
        return "redirect:/liberacoes";
    }

    @GetMapping("/liberacoes/turma/nova")
    public String novaTurma(Model model) {
        model.addAttribute("form", new LiberacaoTurmaDTO());
        carregarOpcoes(model);
        return "emissao-liberacao-turma";
    }

    @PostMapping("/liberacoes/turma/salvar")
    public String salvarTurma(@ModelAttribute("form") LiberacaoTurmaDTO form, Model model, RedirectAttributes redirect) {
        try {
            Liberacao l = service.emitirTurma(form);
            redirect.addFlashAttribute("mensagem", "Liberação " + l.getNumero() + " da turma emitida com sucesso!");
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "emissao-liberacao-turma";
        }
        return "redirect:/liberacoes";
    }

    private void carregarOpcoes(Model model) {
        model.addAttribute("alunos", alunoService.listar());
        model.addAttribute("turmas", turmaService.listar());
        model.addAttribute("atendentes", secretariaService.listar());
        model.addAttribute("categorias", CategoriaLiberacao.values());
    }

    // =====================================================================
    // AUTORIZAÇÃO DO PROFESSOR
    // =====================================================================

    @GetMapping("/liberacoes/{id}/professor")
    public String paginaProfessor(@PathVariable Long id, Model model) {
        carregarDocumento(id, model);
        return "autorizacao-professor";
    }

    @PostMapping("/liberacoes/{id}/professor/autorizar")
    public String professorAutorizar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.professorAutorizar(id);
            redirect.addFlashAttribute("mensagem", "Saída autorizada pelo professor!");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/professor/autorizacoes";
    }

    @PostMapping("/liberacoes/{id}/professor/recusar")
    public String professorRecusar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.professorRecusar(id);
            redirect.addFlashAttribute("mensagem", "Saída recusada pelo professor.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/professor/autorizacoes";
    }

    // =====================================================================
    // AUTORIZAÇÃO DO PORTEIRO
    // =====================================================================

    @GetMapping("/liberacoes/{id}/porteiro")
    public String paginaPorteiro(@PathVariable Long id, Model model) {
        carregarDocumento(id, model);
        return "autorizacao-porteiro";
    }

    @PostMapping("/liberacoes/{id}/porteiro/autorizar")
    public String porteiroAutorizar(@PathVariable Long id,
                                    @RequestParam(required = false) Long porteiroId,
                                    @RequestParam(defaultValue = "false") boolean confirmacaoDocumento,
                                    @RequestParam(defaultValue = "false") boolean confirmacaoProfessor,
                                    RedirectAttributes redirect) {
        try {
            service.porteiroLiberar(id, porteiroId, confirmacaoDocumento, confirmacaoProfessor);
            redirect.addFlashAttribute("mensagem", "Saída do aluno autorizada!");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/liberacoes/" + id + "/porteiro";
        }
        return "redirect:/porteiro/saidas";
    }

    @PostMapping("/liberacoes/{id}/porteiro/negar")
    public String porteiroNegar(@PathVariable Long id,
                                @RequestParam(required = false) Long porteiroId,
                                RedirectAttributes redirect) {
        try {
            service.porteiroNegar(id, porteiroId);
            redirect.addFlashAttribute("mensagem", "A saída do aluno não foi autorizada.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/porteiro/saidas";
    }

    // Dados comuns às telas de documento (professor e porteiro)
    private void carregarDocumento(Long id, Model model) {
        Liberacao l = service.buscarPorId(id);
        model.addAttribute("liberacao", l);
        model.addAttribute("aulasTexto", service.aulasAfetadasTexto(l));
        model.addAttribute("porteiros", porteiroService.listar());
    }

}
