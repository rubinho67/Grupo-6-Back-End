package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.DTO.PorteiroDTO;
import br.com.ifmt.liberacao.model.Porteiro;
import br.com.ifmt.liberacao.service.PorteiroService;
import br.com.ifmt.liberacao.service.RegraNegocioException;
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
@RequestMapping("/porteiros")
public class PorteiroController {

    @Autowired
    private PorteiroService service;


    @GetMapping
    public String listar(Model model) {
        ListaView lista = new ListaView("Porteiros", "Responsáveis pela portaria", "/porteiros");
        lista.setColunas(List.of("Código", "Nome", "Telefone"));
        lista.setNovoRotulo("+ Cadastrar porteiro");
        lista.setNovoUrl("/porteiros/novo");
        for (Porteiro x : service.listar()) {
            lista.addLinha(x.getId(), x.getCodigo(), x.getNome(), ListaView.valor(x.getTelefone()));
        }
        model.addAttribute("lista", lista);
        return "lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("porteiro", new PorteiroDTO());
        carregarOpcoes(model);
        return "cadastro-porteiro";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("porteiro", service.buscarPorId(id));
        carregarOpcoes(model);
        return "cadastro-porteiro";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("porteiro") PorteiroDTO dto, Model model, RedirectAttributes redirect) {
        try {
            service.salvar(dto);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "cadastro-porteiro";
        }
        redirect.addFlashAttribute("mensagem", "Porteiro salvo com sucesso!");
        return "redirect:/porteiros";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
            redirect.addFlashAttribute("mensagem", "Registro excluído com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/porteiros";
    }

    // Listas que alimentam os <select> / <datalist> do formulário
    private void carregarOpcoes(Model model) {
    }

}
