package br.edu.ufscar.biblioteca.controller;

import br.edu.ufscar.biblioteca.service.spec.IMovimentacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/historico")
public class HistoricoController {

    @Autowired
    private IMovimentacaoService service;

    @GetMapping
    public String listar(@RequestParam(required = false) String tipo, Model model) {
        model.addAttribute("movimentacoes", service.listarPorTipo(tipo));
        model.addAttribute("tipoSelecionado", tipo);
        return "historico/lista";
    }
}
