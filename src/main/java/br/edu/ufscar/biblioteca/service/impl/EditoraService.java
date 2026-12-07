package br.edu.ufscar.biblioteca.service.impl;

import br.edu.ufscar.biblioteca.domain.Editora;
import br.edu.ufscar.biblioteca.repository.EditoraRepository;
import br.edu.ufscar.biblioteca.repository.LivroRepository;
import br.edu.ufscar.biblioteca.service.spec.IEditoraService;
import br.edu.ufscar.biblioteca.service.spec.IMovimentacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class EditoraService implements IEditoraService {

    @Autowired
    private EditoraRepository editoras;

    @Autowired
    private LivroRepository livros;

    @Autowired
    private IMovimentacaoService movimentacoes;

    @Override
    @Transactional(readOnly = true)
    public List<Editora> listar() { return editoras.findAllByOrderByRazaoSocialAsc(); }

    @Override
    @Transactional(readOnly = true)
    public Editora buscarPorId(Long id) {
        return editoras.findById(id).orElseThrow(() -> new IllegalArgumentException("Editora não encontrada."));
    }

    @Override
    public Editora salvar(Editora editora, String responsavel) {
        String cnpj = editora.getCnpj() == null ? "" : editora.getCnpj().replaceAll("\\D", "");
        boolean novo = editora.getId() == null;
        boolean duplicado = novo ? editoras.existsByCnpj(cnpj) : editoras.existsByCnpjAndIdNot(cnpj, editora.getId());
        if (duplicado) throw new IllegalArgumentException("Já existe uma editora cadastrada com este CNPJ.");
        editora.setCnpj(cnpj);
        Editora salva = editoras.save(editora);
        movimentacoes.registrar(novo ? "EDITORA_CADASTRADA" : "EDITORA_ATUALIZADA",
            "Editora '" + salva.getRazaoSocial() + "' salva.", responsavel);
        return salva;
    }

    @Override
    public void excluir(Long id, String responsavel) {
        Editora e = buscarPorId(id);
        if (livros.existsByEditoraId(id)) throw new IllegalArgumentException("Não é possível excluir uma editora vinculada a livros.");
        editoras.delete(e);
        movimentacoes.registrar("EDITORA_EXCLUIDA", "Editora '" + e.getRazaoSocial() + "' excluída.", responsavel);
    }
}
