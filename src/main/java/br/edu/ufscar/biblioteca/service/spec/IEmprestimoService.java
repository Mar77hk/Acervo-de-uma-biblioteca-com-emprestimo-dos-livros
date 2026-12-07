package br.edu.ufscar.biblioteca.service.spec;

import br.edu.ufscar.biblioteca.domain.Emprestimo;
import java.util.List;

public interface IEmprestimoService {
    List<Emprestimo> listar();
    List<Emprestimo> listarAbertos();
    void emprestar(Long exemplarId, Long usuarioId, int dias, String identificadorFuncionario);
    void devolver(Long emprestimoId, boolean avaria, String observacao, String identificadorFuncionario);
}
