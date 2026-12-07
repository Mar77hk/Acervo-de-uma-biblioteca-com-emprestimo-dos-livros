package br.edu.ufscar.biblioteca.service.impl;

import br.edu.ufscar.biblioteca.domain.EstadoExemplar;
import br.edu.ufscar.biblioteca.domain.Exemplar;
import br.edu.ufscar.biblioteca.domain.Livro;
import br.edu.ufscar.biblioteca.repository.EditoraRepository;
import br.edu.ufscar.biblioteca.repository.ExemplarRepository;
import br.edu.ufscar.biblioteca.repository.LivroRepository;
import br.edu.ufscar.biblioteca.service.spec.ILivroService;
import br.edu.ufscar.biblioteca.service.spec.IMovimentacaoService;
import br.edu.ufscar.biblioteca.web.LivroForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LivroService implements ILivroService {

    @Autowired
    private LivroRepository livros;

    @Autowired
    private EditoraRepository editoras;

    @Autowired
    private ExemplarRepository exemplares;

    @Autowired
    private IMovimentacaoService movimentacoes;

    @Override
    @Transactional(readOnly = true)
    public List<Livro> buscar(String titulo, String autor, String editora, String isbn) {
        return livros.buscarComFiltros(vazioParaNull(titulo), vazioParaNull(autor), vazioParaNull(editora), vazioParaNull(isbn));
    }

    @Override
    @Transactional(readOnly = true)
    public Livro buscarPorId(Long id) {
        return livros.findById(id).orElseThrow(() -> new IllegalArgumentException("Livro não encontrado."));
    }

    @Override
    @Transactional(readOnly = true)
    public long contar() { return livros.count(); }

    @Override
    @Transactional(readOnly = true)
    public LivroForm montarFormulario(Long id) {
        Livro livro = buscarPorId(id);
        LivroForm f = new LivroForm();
        f.setId(id);
        f.setTitulo(livro.getTitulo());
        f.setNumeroVolume(livro.getNumeroVolume());
        f.setIsbn(livro.getIsbn());
        f.setEditoraId(livro.getEditora().getId());
        f.setAutores(String.join("; ", livro.getAutores()));
        f.setQuantidadeExemplares((int) exemplares.countByLivroId(id));
        return f;
    }

    @Override
    public Livro salvar(LivroForm form, String responsavel) {
        boolean novo = form.getId() == null;
        String isbn = form.getIsbn().replace("-", "").trim();
        boolean isbnDuplicado = novo ? livros.existsByIsbn(isbn) : livros.existsByIsbnAndIdNot(isbn, form.getId());
        if (isbnDuplicado) throw new IllegalArgumentException("Já existe um livro cadastrado com este ISBN.");
        List<String> nomesAutores = separarAutores(form.getAutores());
        if (nomesAutores.isEmpty()) throw new IllegalArgumentException("Informe pelo menos um autor.");

        Livro livro = novo ? new Livro() : buscarPorId(form.getId());
        livro.setTitulo(form.getTitulo().trim());
        livro.setNumeroVolume(form.getNumeroVolume());
        livro.setIsbn(isbn);
        livro.setEditora(editoras.findById(form.getEditoraId())
            .orElseThrow(() -> new IllegalArgumentException("Selecione uma editora cadastrada.")));
        livro.setAutores(nomesAutores);
        Livro salvo = livros.save(livro);

        long existentes = novo ? 0 : exemplares.countByLivroId(salvo.getId());
        int desejados = form.getQuantidadeExemplares() == null ? (int) existentes : form.getQuantidadeExemplares();
        int adicionar = (int) Math.max(0, desejados - existentes);
        for (int i = 0; i < adicionar; i++) {
            Exemplar ex = new Exemplar();
            ex.setLivro(salvo);
            ex.setCodigoPatrimonio("EX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            ex.setEstado(EstadoExemplar.DISPONIVEL);
            exemplares.save(ex);
        }
        movimentacoes.registrar(novo ? "LIVRO_CADASTRADO" : "LIVRO_ATUALIZADO",
            "Livro '" + salvo.getTitulo() + "' " + (novo ? "cadastrado" : "atualizado") + ".", responsavel);
        if (adicionar > 0) movimentacoes.registrar("EXEMPLAR_CADASTRADO",
            adicionar + " exemplar(es) adicionado(s) ao livro '" + salvo.getTitulo() + "'.", responsavel);
        return salvo;
    }

    /** Converte "Autor 1; Autor 2" (separados por ponto e vírgula ou quebra de linha) em lista de nomes. */
    private List<String> separarAutores(String texto) {
        List<String> nomes = new ArrayList<>();
        if (texto == null) return nomes;
        for (String parte : texto.split("[;\\n\\r]+")) {
            String nome = parte.trim();
            if (nome.isEmpty()) continue;
            if (nome.length() > 120) throw new IllegalArgumentException("Cada nome de autor deve ter no máximo 120 caracteres.");
            if (nomes.stream().noneMatch(n -> n.equalsIgnoreCase(nome))) nomes.add(nome);
        }
        return nomes;
    }

    private String vazioParaNull(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }
}
