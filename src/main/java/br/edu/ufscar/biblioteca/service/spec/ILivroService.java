package br.edu.ufscar.biblioteca.service.spec;

import br.edu.ufscar.biblioteca.domain.Livro;
import br.edu.ufscar.biblioteca.web.LivroForm;
import java.util.List;

public interface ILivroService {
    List<Livro> buscar(String titulo, String autor, String editora, String isbn);
    Livro buscarPorId(Long id);
    LivroForm montarFormulario(Long id);
    Livro salvar(LivroForm form, String responsavel);
    long contar();
}
