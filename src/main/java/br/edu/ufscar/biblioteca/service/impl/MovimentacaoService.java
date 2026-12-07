package br.edu.ufscar.biblioteca.service.impl;

import br.edu.ufscar.biblioteca.domain.Movimentacao;
import br.edu.ufscar.biblioteca.repository.MovimentacaoRepository;
import br.edu.ufscar.biblioteca.service.spec.IMovimentacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class MovimentacaoService implements IMovimentacaoService {

    @Autowired
    private MovimentacaoRepository repository;

    @Override
    public void registrar(String tipo, String descricao, String responsavel) {
        Movimentacao m = new Movimentacao();
        m.setTipo(tipo);
        m.setDescricao(descricao);
        m.setResponsavel((responsavel == null || responsavel.isBlank()) ? "Sistema" : responsavel);
        repository.save(m);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movimentacao> listar() { return repository.findAllByOrderByDataHoraDesc(); }

    @Override
    @Transactional(readOnly = true)
    public List<Movimentacao> listarPorTipo(String tipo) {
        return (tipo == null || tipo.isBlank()) ? listar() : repository.findByTipoOrderByDataHoraDesc(tipo);
    }
}
