package br.edu.ufscar.biblioteca.service.spec;

import br.edu.ufscar.biblioteca.domain.Movimentacao;
import java.util.List;

public interface IMovimentacaoService {
    void registrar(String tipo, String descricao, String responsavel);
    List<Movimentacao> listar();
    List<Movimentacao> listarPorTipo(String tipo);
}
