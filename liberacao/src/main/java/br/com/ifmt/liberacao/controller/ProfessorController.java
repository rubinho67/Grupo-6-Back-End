package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.DTO.ProfessorDTO;
import br.com.ifmt.liberacao.model.Professor;
import br.com.ifmt.liberacao.service.DepartamentoService;
import br.com.ifmt.liberacao.service.ProfessorService;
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
@RequestMapping("/professores")
public class ProfessorController {

    @Autowired
    private ProfessorService service;

    @Autowired
    private TurmaService turmaService;

    @Autowired
    private DepartamentoService departamentoService;


    @GetMapping
    public String listar(Model model) {
        ListaView lista = new ListaView("Professores", "Professores cadastrados no sistema", "/professores");
        lista.setColunas(List.of("Código", "Nome", "Disciplina", "Departamento", "E-mail"));
        lista.setNovoRotulo("+ Cadastrar professor");
        lista.setNovoUrl("/professores/novo");
        for (Professor x : service.listar()) {
            lista.addLinha(x.getId(), x.getCodigo(), x.getNome(), ListaView.valor(x.getDisciplina()), ListaView.valor(x.getDepartamento() == null ? null : x.getDepartamento().getNome()), ListaView.valor(x.getEmail()));
        }
        model.addAttribute("lista", lista);
        return "lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("professor", new ProfessorDTO());
        carregarOpcoes(model);
        return "cadastro-professor";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("professor", service.buscarPorId(id));
        carregarOpcoes(model);
        return "cadastro-professor";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("professor") ProfessorDTO dto, Model model, RedirectAttributes redirect) {
        try {
            service.salvar(dto);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "cadastro-professor";
        }
        redirect.addFlashAttribute("mensagem", "Professor salvo com sucesso!");
        return "redirect:/professores";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
            redirect.addFlashAttribute("mensagem", "Registro excluído com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/professores";
    }

    // Listas que alimentam os <select> / <datalist> do formulário
    private void carregarOpcoes(Model model) {
        model.addAttribute("turmas", turmaService.listar());
        model.addAttribute("departamentos", departamentoService.listar());
    }

}
