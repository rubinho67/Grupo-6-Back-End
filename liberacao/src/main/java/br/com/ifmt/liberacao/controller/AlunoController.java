package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.AlunoDTO;
import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.model.Aluno;
import br.com.ifmt.liberacao.service.AlunoService;
import br.com.ifmt.liberacao.service.RegraNegocioException;
import br.com.ifmt.liberacao.service.TurmaService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alunos")
public class AlunoController {

    @Autowired
    private AlunoService service;

    @Autowired
    private TurmaService turmaService;


    @GetMapping
    public String listar(Model model) {
        ListaView lista = new ListaView("Alunos", "Alunos cadastrados no sistema", "/alunos");
        lista.setColunas(List.of("Matrícula", "Nome", "Turma", "Responsável", "Telefone"));
        lista.setNovoRotulo("+ Cadastrar aluno");
        lista.setNovoUrl("/alunos/novo");
        for (Aluno x : service.listar()) {
            lista.addLinha(x.getId(), x.getMatricula(), x.getNome(), x.getTurma().getNome(), x.getResponsavel(), ListaView.valor(x.getTelefone()));
        }
        model.addAttribute("lista", lista);
        return "lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("aluno", new AlunoDTO());
        carregarOpcoes(model);
        return "cadastro-aluno";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("aluno", service.buscarPorId(id));
        carregarOpcoes(model);
        return "cadastro-aluno";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("aluno") AlunoDTO dto, Model model, RedirectAttributes redirect) {
        try {
            service.salvar(dto);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "cadastro-aluno";
        }
        redirect.addFlashAttribute("mensagem", "Aluno salvo com sucesso!");
        return "redirect:/alunos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
            redirect.addFlashAttribute("mensagem", "Registro excluído com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/alunos";
    }

    // Listas que alimentam os <select> / <datalist> do formulário
    private void carregarOpcoes(Model model) {
        model.addAttribute("turmas", turmaService.listar());
    }

}
