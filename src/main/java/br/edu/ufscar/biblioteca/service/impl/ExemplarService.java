package br.edu.ufscar.biblioteca.service.impl;

import br.edu.ufscar.biblioteca.domain.EstadoExemplar;
import br.edu.ufscar.biblioteca.domain.Exemplar;
import br.edu.ufscar.biblioteca.repository.ExemplarRepository;
import br.edu.ufscar.biblioteca.service.spec.IExemplarService;
import br.edu.ufscar.biblioteca.service.spec.IMovimentacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ExemplarService implements IExemplarService {

    @Autowired
    private ExemplarRepository exemplares;

    @Autowired
    private IMovimentacaoService movimentacoes;

    @Override
    @Transactional(readOnly = true)
    public List<Exemplar> listar() { return exemplares.findAllByOrderByIdDesc(); }

    @Override
    @Transactional(readOnly = true)
    public List<Exemplar> listarDisponiveis() { return exemplares.findByEstadoOrderByIdAsc(EstadoExemplar.DISPONIVEL); }

    @Override
    @Transactional(readOnly = true)
    public long contarPorLivro(Long livroId) { return exemplares.countByLivroId(livroId); }

    @Override
    @Transactional(readOnly = true)
    public long contarDisponiveisPorLivro(Long livroId) {
        return exemplares.countByLivroIdAndEstado(livroId, EstadoExemplar.DISPONIVEL);
    }

    @Override
    public void alterarEstado(Long id, EstadoExemplar estado, String observacao, String responsavel) {
        Exemplar ex = exemplares.findById(id).orElseThrow(() -> new IllegalArgumentException("Exemplar não encontrado."));
        if (ex.getEstado() == EstadoExemplar.EMPRESTADO) throw new IllegalArgumentException("Um exemplar emprestado não pode ser alterado aqui.");
        ex.setEstado(estado);
        ex.setObservacoes(observacao);
        exemplares.save(ex);
        String tipo = estado == EstadoExemplar.DESCARTADO ? "DESCARTE" : "MANUTENCAO";
        movimentacoes.registrar(tipo, "Exemplar " + ex.getCodigoPatrimonio() + " alterado para " + estado + ". " + (observacao == null ? "" : observacao), responsavel);
    }
}
