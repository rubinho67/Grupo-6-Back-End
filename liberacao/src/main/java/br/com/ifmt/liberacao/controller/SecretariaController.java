package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.DTO.SecretariaDTO;
import br.com.ifmt.liberacao.model.Secretaria;
import br.com.ifmt.liberacao.service.DepartamentoService;
import br.com.ifmt.liberacao.service.RegraNegocioException;
import br.com.ifmt.liberacao.service.SecretariaService;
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
@RequestMapping("/secretarias")
public class SecretariaController {

    @Autowired
    private SecretariaService service;

    @Autowired
    private DepartamentoService departamentoService;


    @GetMapping
    public String listar(Model model) {
        ListaView lista = new ListaView("Secretaria", "Atendentes da secretaria", "/secretarias");
        lista.setColunas(List.of("Código", "Nome", "Departamento", "Telefone", "E-mail"));
        lista.setNovoRotulo("+ Cadastrar atendente");
        lista.setNovoUrl("/secretarias/novo");
        for (Secretaria x : service.listar()) {
            lista.addLinha(x.getId(), x.getCodigo(), x.getNome(), ListaView.valor(x.getDepartamento() == null ? null : x.getDepartamento().getNome()), ListaView.valor(x.getTelefone()), ListaView.valor(x.getEmail()));
        }
        model.addAttribute("lista", lista);
        return "lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("secretaria", new SecretariaDTO());
        carregarOpcoes(model);
        return "cadastro-secretaria";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("secretaria", service.buscarPorId(id));
        carregarOpcoes(model);
        return "cadastro-secretaria";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("secretaria") SecretariaDTO dto, Model model, RedirectAttributes redirect) {
        try {
            service.salvar(dto);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "cadastro-secretaria";
        }
        redirect.addFlashAttribute("mensagem", "Atendente salvo(a) com sucesso!");
        return "redirect:/secretarias";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
            redirect.addFlashAttribute("mensagem", "Registro excluído com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/secretarias";
    }

    // Listas que alimentam os <select> / <datalist> do formulário
    private void carregarOpcoes(Model model) {
        model.addAttribute("departamentos", departamentoService.listar());
    }

}
