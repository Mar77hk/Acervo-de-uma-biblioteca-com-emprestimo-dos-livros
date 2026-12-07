package br.edu.ufscar.biblioteca.service.spec;

import br.edu.ufscar.biblioteca.domain.EstadoExemplar;
import br.edu.ufscar.biblioteca.domain.Exemplar;
import java.util.List;

public interface IExemplarService {
    List<Exemplar> listar();
    List<Exemplar> listarDisponiveis();
    long contarPorLivro(Long livroId);
    long contarDisponiveisPorLivro(Long livroId);
    void alterarEstado(Long id, EstadoExemplar estado, String observacao, String responsavel);
}
