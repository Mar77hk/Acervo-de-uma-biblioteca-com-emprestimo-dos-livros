package br.edu.ufscar.biblioteca.service.spec;

import br.edu.ufscar.biblioteca.domain.Editora;
import java.util.List;

public interface IEditoraService {
    List<Editora> listar();
    Editora buscarPorId(Long id);
    Editora salvar(Editora editora, String responsavel);
    void excluir(Long id, String responsavel);
}
