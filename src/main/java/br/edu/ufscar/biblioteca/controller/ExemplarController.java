package br.edu.ufscar.biblioteca.controller;

import br.edu.ufscar.biblioteca.domain.EstadoExemplar;
import br.edu.ufscar.biblioteca.service.spec.IExemplarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/exemplares")
public class ExemplarController {

    @Autowired
    private IExemplarService service;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("exemplares", service.listar());
        return "exemplares/lista";
    }

    @PostMapping("/{id}/manutencao")
    public String manutencao(@PathVariable Long id, @RequestParam(defaultValue = "") String observacao,
                             Authentication auth, RedirectAttributes redirect) {
        return alterar(id, EstadoExemplar.MANUTENCAO, observacao, auth, redirect, "Exemplar encaminhado para manutenção.");
    }

    @PostMapping("/{id}/descartar")
    public String descartar(@PathVariable Long id, @RequestParam(defaultValue = "") String observacao,
                            Authentication auth, RedirectAttributes redirect) {
        return alterar(id, EstadoExemplar.DESCARTADO, observacao, auth, redirect, "Exemplar descartado.");
    }

    private String alterar(Long id, EstadoExemplar estado, String observacao, Authentication auth,
                           RedirectAttributes redirect, String mensagemSucesso) {
        try {
            service.alterarEstado(id, estado, observacao, auth.getName());
            redirect.addFlashAttribute("sucesso", mensagemSucesso);
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/exemplares";
    }
}
